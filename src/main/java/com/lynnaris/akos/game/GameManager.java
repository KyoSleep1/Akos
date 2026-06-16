package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.registry.MinigameRegistry;
import com.lynnaris.akos.game.team.TeamSession;
import com.lynnaris.akos.minigame.AbstractMinigame;

import com.lynnaris.akos.minigame.MinigameDefinition;
import java.util.Objects;
import java.util.Optional;

public final class GameManager {

  private static GameLifecycleState currentState = GameLifecycleState.IDLE;
  private static GameSession currentSession;
  private static AbstractMinigame activeMinigame;

  private GameManager() {
  }

  public static GameSession start(String gameId, TeamSession teamSession) {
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
      return session;
    } catch (RuntimeException exception) {
      resetActiveState();
      throw exception;
    }
  }

  public static GameSession stop() {
    if (activeMinigame == null || currentSession == null || currentState.canStartNewSession()) {
      throw new GameLifecycleException("There is no active minigame to stop.");
    }

    transitionCurrentSession(GameLifecycleState.STOPPING);

    try {
      activeMinigame.onStop(currentSession);
      transitionCurrentSession(GameLifecycleState.FINISHED);
      activeMinigame.onSessionComplete(currentSession);
      return currentSession;
    } finally {
      activeMinigame = null;
    }
  }

  public static GameSession restoreActiveSession(GameSession session) {
    requireStartable();
    Objects.requireNonNull(session, "session");

    GameLifecycleState restoredState = session.getLifecycleState();

    if (restoredState.canStartNewSession() || restoredState == GameLifecycleState.RESTORING) {
      throw new GameLifecycleException("Only interrupted sessions can be restored.");
    }

    final String minigameId = session.getMinigameId();
    final AbstractMinigame minigame = MinigameRegistry.find(minigameId)
        .map(MinigameDefinition::create)
        .orElseThrow(() -> new GameLifecycleException(
            "No minigame found with id '" + minigameId + "'."
        ));

    try {
      activeMinigame = minigame;
      currentSession = session;

      session.transitionTo(GameLifecycleState.RESTORING);
      currentState = session.getLifecycleState();

      minigame.onRestore(session);

      transitionCurrentSession(restoredState);
      return session;
    } catch (RuntimeException exception) {
      resetActiveState();
      throw exception;
    }
  }

  public static PlayerSessionState disconnectPlayer(java.util.UUID playerId) {
    GameSession session = requireActiveSession();
    PlayerSessionState playerState = session.disconnectPlayer(playerId);
    activeMinigame.onPlayerDisconnect(session, playerState);
    return playerState;
  }

  public static PlayerSessionState reconnectPlayer(java.util.UUID playerId) {
    GameSession session = requireActiveSession();
    PlayerSessionState playerState = session.reconnectPlayer(playerId);
    activeMinigame.onPlayerReconnect(session, playerState);
    return playerState;
  }

  public static PlayerSessionState markPlayerDead(java.util.UUID playerId) {
    GameSession session = requireActiveSession();
    PlayerSessionState playerState = session.markPlayerDead(playerId);
    activeMinigame.onPlayerDeath(session, playerState);
    return playerState;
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

  private static void transitionCurrentSession(GameLifecycleState nextState) {
    if (currentSession == null) {
      throw new GameLifecycleException("There is no current session to transition.");
    }

    currentSession.transitionTo(nextState);
    currentState = currentSession.getLifecycleState();
  }

  private static void resetActiveState() {
    activeMinigame = null;
    currentSession = null;
    currentState = GameLifecycleState.IDLE;
  }

  public static Optional<String> getCurrentGameId() {
    return getCurrentSession().map(GameSession::getMinigameId);
  }

  public static Optional<GameSession> getCurrentSession() {
    return Optional.ofNullable(currentSession);
  }

  public static GameLifecycleState getCurrentState() {
    return currentState;
  }

  public static boolean isRunning() {
    return currentState == GameLifecycleState.RUNNING;
  }
}
