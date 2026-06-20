package com.lynnaris.akos.game;

import com.hypixel.hytale.logger.HytaleLogger;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.history.MatchHistoryEntry;
import com.lynnaris.akos.game.history.MatchHistoryStore;
import com.lynnaris.akos.game.history.MatchResult;
import com.lynnaris.akos.game.player.PlayerEliminationCause;
import com.lynnaris.akos.game.player.PlayerRecoveryState;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.ranking.MinigameRankingSnapshot;
import com.lynnaris.akos.game.ranking.RankingEntry;
import com.lynnaris.akos.game.ranking.RankingStore;
import com.lynnaris.akos.game.runtime.GameTickService;
import com.lynnaris.akos.registry.MinigameRegistry;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.StorageException;
import com.lynnaris.akos.game.storage.StorageManager;
import com.lynnaris.akos.game.storage.StorageProvider;
import com.lynnaris.akos.game.team.TeamSession;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import com.lynnaris.akos.game.world.WorldRestoreTarget;
import com.lynnaris.akos.minigame.AbstractMinigame;
import com.lynnaris.akos.minigame.MinigameDefinition;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;

public final class GameManager {

  private static final long AUTOSAVE_INTERVAL_TICKS = 20L;
  private static final ReentrantLock STATE_LOCK = new ReentrantLock();
  private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

  private static GameLifecycleState currentState = GameLifecycleState.IDLE;
  private static GameSession currentSession;
  private static AbstractMinigame activeMinigame;
  private static StorageProvider storageProvider = StorageProvider.noStorage();
  private static MatchHistoryStore historyStore = MatchHistoryStore.empty();
  private static RankingStore rankingStore = RankingStore.empty();

  private GameManager() {
  }

  public static void init() {
    STATE_LOCK.lock();

    try {
      resetActiveState();
      storageProvider = StorageManager.getProvider();
      loadPersistentStores();

      try {
        restorePersistedSession();
        GameTickService.init();
      } catch (RuntimeException exception) {
        throw new StorageException("Failed to restore persisted session.", exception);
      }
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void shutdown() {
    STATE_LOCK.lock();

    try {
      if (currentSession != null && currentState.isInProgress()) {
        saveCurrentSession();
      }

      resetActiveState();
      storageProvider = StorageProvider.noStorage();
      historyStore = MatchHistoryStore.empty();
      rankingStore = RankingStore.empty();
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession start(String gameId, TeamSession teamSession) {
    STATE_LOCK.lock();

    try {
      if (gameId == null || gameId.isBlank()) {
        throw new GameLifecycleException("Cannot start a minigame with a blank id.");
      }

      Objects.requireNonNull(teamSession, "teamSession");
      requireStartable();

      final AbstractMinigame minigame = MinigameRegistry.find(gameId)
          .map(MinigameDefinition::create)
          .orElseThrow(() -> new GameLifecycleException(
              "No minigame found with id '" + gameId + "'."
          ));

      GameSession session = GameSession.create(gameId, teamSession);

      try {
        activeMinigame = minigame;
        currentSession = session;
        currentState = session.getLifecycleState();

        minigame.onSessionCreate(session);
        transitionCurrentSession(GameLifecycleState.STARTING);

        minigame.onStart(session);
        transitionCurrentSession(GameLifecycleState.RUNNING);
        saveCurrentSession();
        logLifecycle("Started minigame '" + gameId + "' in session " + session.getSessionId() + ".");
        return session;
      } catch (RuntimeException exception) {
        resetActiveState();
        throw exception;
      }
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession stop() {
    return complete(MatchResult.ABORTED);
  }

  public static GameSession complete(MatchResult result) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(result, "result");

      if (activeMinigame == null || currentSession == null || currentState.canStartNewSession()) {
        throw new GameLifecycleException("There is no active minigame to stop.");
      }

      if (currentState == GameLifecycleState.STOPPING) {
        throw new GameLifecycleException("The active minigame is already stopping.");
      }

      transitionCurrentSession(GameLifecycleState.STOPPING);

      try {
        activeMinigame.onStop(currentSession);
        transitionCurrentSession(GameLifecycleState.FINISHED);
        activeMinigame.onSessionComplete(currentSession);
        recordFinishedSession(currentSession, result);
        clearPersistedSession();
        logLifecycle("Stopped minigame '" + currentSession.getMinigameId() + "' in session "
            + currentSession.getSessionId() + ".");
        return currentSession;
      } finally {
        activeMinigame = null;
      }
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession restoreActiveSession(GameSession session) {
    STATE_LOCK.lock();

    try {
      requireStartable();
      Objects.requireNonNull(session, "session");

      GameLifecycleState restoredState = session.getLifecycleState();

      if (restoredState.canStartNewSession() || restoredState == GameLifecycleState.RESTORING) {
        throw new GameLifecycleException("Only interrupted sessions can be restored.");
      }

      session.validateForRestore();

      final String minigameId = session.getMinigameId();
      final AbstractMinigame minigame = MinigameRegistry.find(minigameId)
          .map(MinigameDefinition::create)
          .orElseThrow(() -> new GameLifecycleException(
              "No minigame found with id '" + minigameId + "'."
          ));

      try {
        activeMinigame = minigame;
        currentSession = session;
        currentSession.preparePlayersForRestore();

        session.transitionTo(GameLifecycleState.RESTORING);
        currentState = session.getLifecycleState();

        minigame.onRestore(session);

        transitionCurrentSession(restoredState);
        saveCurrentSession();
        logLifecycle("Restored minigame '" + minigameId + "' in session " + session.getSessionId()
            + " to " + restoredState + ".");
        return session;
      } catch (RuntimeException exception) {
        resetActiveState();
        throw exception;
      }
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static PlayerSessionState disconnectPlayer(java.util.UUID playerId) {
    return disconnectPlayer(playerId, null);
  }

  public static PlayerSessionState disconnectPlayer(
      java.util.UUID playerId,
      PlayerRecoveryState recoveryState
  ) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      PlayerSessionState playerState = session.disconnectPlayer(playerId, recoveryState);
      activeMinigame.onPlayerDisconnect(session, playerState);
      saveCurrentSession();
      return playerState;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void reconnectPlayer(UUID playerId) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      PlayerSessionState playerState = session.reconnectPlayer(playerId);
      activeMinigame.onPlayerReconnect(session, playerState);
      saveCurrentSession();
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void markPlayerDead(UUID playerId) {
    markPlayerDead(playerId, PlayerEliminationCause.ACTIVE_GAMEPLAY);
  }

  public static void markPlayerDead(
      UUID playerId,
      PlayerEliminationCause eliminationCause
  ) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      PlayerSessionState playerState = session.markPlayerDead(playerId, eliminationCause);
      activeMinigame.onPlayerDeath(session, playerState);
      saveCurrentSessionIfStillActive(session);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static PlayerSessionState markPlayerProxyDead(java.util.UUID playerId) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      PlayerSessionState playerState = session.markPlayerProxyDead(playerId);
      activeMinigame.onPlayerDeath(session, playerState);
      saveCurrentSessionIfStillActive(session);
      return playerState;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static PlayerSessionState markDisconnectedPlayerTimedOut(java.util.UUID playerId) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      PlayerSessionState playerState = session.markDisconnectedPlayerTimedOut(playerId);
      activeMinigame.onPlayerDeath(session, playerState);
      saveCurrentSessionIfStillActive(session);
      return playerState;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void tick() {
    STATE_LOCK.lock();

    try {
      GameSession session = requireRunningSession();
      activeMinigame.onTick(session);

      if (currentSession != session || !currentState.countsAsActiveGameplay()) {
        return;
      }

      session.recordTick();

      if (session.getTickCount() % AUTOSAVE_INTERVAL_TICKS == 0) {
        saveCurrentSession();
        logLifecycle("Autosaved session " + session.getSessionId() + " at tick " + session.getTickCount() + ".");
      }

    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession completeActiveMinigame(String triggerId) {
    STATE_LOCK.lock();

    try {
      if (triggerId == null || triggerId.isBlank()) {
        throw new GameLifecycleException("Completion trigger id cannot be blank.");
      }

      GameSession session = requireRunningSession();

      if (!activeMinigame.acceptsCompletionTrigger(session, triggerId)) {
        throw new GameLifecycleException(
            "Completion trigger '" + triggerId + "' is not accepted by minigame '" + session.getMinigameId() + "'."
        );
      }

      activeMinigame.onCompletionTriggerAccepted(session, triggerId);
      saveCurrentSession();
      return complete(MatchResult.COMPLETED);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession failActiveMinigame(String reason) {
    STATE_LOCK.lock();

    try {
      requireActiveSession();
      logLifecycle("Failing active minigame. Reason: " + (reason == null || reason.isBlank() ? "unspecified" : reason));
      return complete(MatchResult.FAILED);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession timeoutActiveMinigame() {
    STATE_LOCK.lock();

    try {
      GameSession session = requireRunningSession();
      activeMinigame.onTimeout(session);

      if (currentSession != session || currentState.canStartNewSession()) {
        return session;
      }

      saveCurrentSession();
      return complete(MatchResult.FAILED);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSessionSnapshot snapshotCurrentSession() {
    STATE_LOCK.lock();

    try {
      if (currentSession == null) {
        throw new GameLifecycleException("There is no current session to snapshot.");
      }

      return currentSession.snapshot();
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession restoreSavedSession(GameSessionSnapshot snapshot) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(snapshot, "snapshot");
      return restoreActiveSession(GameSession.restore(snapshot));
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Optional<GameSession> restorePersistedSession() {
    STATE_LOCK.lock();

    try {
      Optional<GameSessionSnapshot> snapshot = storageProvider.loadActiveSession();
      return snapshot.map(GameManager::restoreSavedSession);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Optional<String> getJoinRejectionReason(java.util.UUID playerId) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(playerId, "playerId");

      if (currentSession == null || currentState.canStartNewSession()) {
        return Optional.empty();
      }

      if (currentSession.isRegisteredPlayer(playerId)) {
        return Optional.empty();
      }

      if (currentSession.getTeamSession().size() >= TeamSession.MAX_PLAYERS) {
        return Optional.of("Match full.");
      }

      return Optional.of("Match already in progress. You are not part of this session.");
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void handlePlayerDisconnect(
      UUID playerId,
      PlayerRecoveryState recoveryState
  ) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(playerId, "playerId");

      Optional<PlayerSessionState> playerState = findRegisteredPlayerForConnectionEvent(playerId);

      if (playerState.isEmpty()) {
        return;
      }

      if (playerState.get().isDisconnected()) {
        playerState.get().refreshRecoveryState(recoveryState);
        saveCurrentSession();
        return;
      }

      disconnectPlayer(playerId, recoveryState);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void handlePlayerConnect(UUID playerId) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(playerId, "playerId");

      Optional<PlayerSessionState> playerState = findRegisteredPlayerForConnectionEvent(playerId);

      if (playerState.isEmpty()) {
        return;
      }

      if (playerState.get().isConnected()) {
        return;
      }

      reconnectPlayer(playerId);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  private static Optional<PlayerSessionState> findRegisteredPlayerForConnectionEvent(UUID playerId) {
    if (activeMinigame == null || currentSession == null || currentState.canStartNewSession()) {
      return Optional.empty();
    }

    return currentSession.findPlayer(playerId);
  }

  public static GameSession reload() {
    STATE_LOCK.lock();

    try {
      if (currentSession != null && currentState.isInProgress()) {
        saveCurrentSession();
      }

      StorageManager.init();
      storageProvider = StorageManager.getProvider();
      loadPersistentStores();
      logLifecycle("Reloaded storage provider: " + storageProvider.describe() + ".");

      if (currentSession == null || currentState.canStartNewSession()) {
        return restorePersistedSession().orElse(null);
      }

      return currentSession;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void saveNow() {
    STATE_LOCK.lock();

    try {
      requireActiveSession();
      saveCurrentSession();
      logLifecycle("Saved active session " + currentSession.getSessionId() + ".");
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void debugResetSession() {
    STATE_LOCK.lock();

    try {
      resetActiveState();
      clearPersistedSession();
      logLifecycle("Debug reset cleared active and persisted session state.");
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void debugResetWorldState() {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      session.clearWorldState();
      saveCurrentSession();
      logLifecycle("Debug reset cleared world state for session " + session.getSessionId() + ".");
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameSession debugSetState(GameLifecycleState nextState) {
    STATE_LOCK.lock();

    try {
      Objects.requireNonNull(nextState, "nextState");
      transitionCurrentSession(nextState);
      saveCurrentSession();
      return currentSession;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static void registerSaveTarget(WorldRestoreTarget target) {
    STATE_LOCK.lock();

    try {
      GameSession session = requireActiveSession();
      session.registerWorldRestoreTarget(target);
      saveCurrentSession();
      logLifecycle("Registered save target '" + target.getTargetId() + "' for session "
          + session.getSessionId() + ".");
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Collection<MatchHistoryEntry> getRunHistory() {
    STATE_LOCK.lock();

    try {
      return historyStore.getAll();
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Collection<MatchHistoryEntry> getRunHistory(String minigameId) {
    STATE_LOCK.lock();

    try {
      return historyStore.getByMinigame(minigameId);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static MinigameRankingSnapshot getRanking(String minigameId) {
    STATE_LOCK.lock();

    try {
      return rankingStore.getMinigameRanking(minigameId);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Collection<RankingEntry> getRanking(String minigameId, TeamSizeCategory teamSizeCategory) {
    STATE_LOCK.lock();

    try {
      return rankingStore.getEntries(minigameId, teamSizeCategory);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  private static void requireStartable() {
    if (!currentState.canStartNewSession()) {
      throw new GameLifecycleException(
          "Cannot start a new minigame while the current state is " + currentState + "."
      );
    }
  }

  private static GameSession requireActiveSession() {
    if (activeMinigame == null || currentSession == null || currentState.canStartNewSession()) {
      throw new GameLifecycleException("There is no active session to update.");
    }

    return currentSession;
  }

  private static GameSession requireRunningSession() {
    GameSession session = requireActiveSession();

    if (!currentState.countsAsActiveGameplay()) {
      throw new GameLifecycleException(
          "Ticks can only be processed while a minigame is running. Current state: " + currentState + "."
      );
    }

    return session;
  }

  private static void transitionCurrentSession(GameLifecycleState nextState) {
    if (currentSession == null) {
      throw new GameLifecycleException("There is no current session to transition.");
    }

    GameLifecycleState previousState = currentSession.getLifecycleState();
    currentSession.transitionTo(nextState);
    currentState = currentSession.getLifecycleState();
    logLifecycle(
        "Session " + currentSession.getSessionId() + " transitioned from " + previousState + " to " + currentState + "."
    );
  }

  private static void resetActiveState() {
    activeMinigame = null;
    currentSession = null;
    currentState = GameLifecycleState.IDLE;
  }

  private static void saveCurrentSession() {
    if (currentSession == null) {
      throw new GameLifecycleException("There is no current session to persist.");
    }

    storageProvider.saveActiveSession(currentSession.snapshot());
  }

  private static void saveCurrentSessionIfStillActive(GameSession session) {
    if (currentSession == session && !currentState.canStartNewSession()) {
      saveCurrentSession();
    }
  }

  private static void clearPersistedSession() {
    storageProvider.clearActiveSession();
  }

  private static void loadPersistentStores() {
    historyStore = MatchHistoryStore.restore(storageProvider.loadRunHistory());
    rankingStore = RankingStore.restore(storageProvider.loadRankings());
  }

  private static void recordFinishedSession(GameSession session, MatchResult result) {
    if (historyStore.containsSession(session.getSessionId())) {
      logLifecycle("Session " + session.getSessionId() + " was already present in match history.");
      return;
    }

    historyStore.record(session.createHistoryEntry(result));
    storageProvider.saveRunHistory(historyStore.snapshot());

    if (result == MatchResult.COMPLETED) {
      rankingStore.record(session.createRankingEntry());
      storageProvider.saveRankings(rankingStore.snapshot());
    }

    logLifecycle("Recorded " + result + " match history for session " + session.getSessionId() + ".");
  }

  public static Optional<String> getCurrentGameId() {
    STATE_LOCK.lock();

    try {
      return getCurrentSession().map(GameSession::getMinigameId);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Optional<GameSession> getCurrentSession() {
    STATE_LOCK.lock();

    try {
      return Optional.ofNullable(currentSession);
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static GameLifecycleState getCurrentState() {
    STATE_LOCK.lock();

    try {
      return currentState;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static boolean isRunning() {
    STATE_LOCK.lock();

    try {
      return currentState == GameLifecycleState.RUNNING;
    } finally {
      STATE_LOCK.unlock();
    }
  }

  public static Collection<MinigameDefinition> getRegisteredGames() {
    return MinigameRegistry.getAll();
  }

  private static void logLifecycle(String message) {
    LOGGER.at(Level.INFO).log(Reference.LOG_PREFIX + " " + message);
  }
}
