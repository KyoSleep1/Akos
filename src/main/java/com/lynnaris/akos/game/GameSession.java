package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.history.MatchHistoryEntry;
import com.lynnaris.akos.game.history.MatchParticipantSnapshot;
import com.lynnaris.akos.game.history.MatchResult;
import com.lynnaris.akos.game.player.PlayerEliminationCause;
import com.lynnaris.akos.game.player.PlayerRecoveryState;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.ranking.RankingEntry;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.team.TeamSession;
import com.lynnaris.akos.game.timing.ActiveTimeTracker;
import com.lynnaris.akos.game.timing.SessionTimingSnapshot;
import com.lynnaris.akos.game.timing.TeamTimingSnapshot;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class GameSession {

    private final UUID sessionId;
    private final String minigameId;
    private final TeamSession teamSession;
    private final Instant createdAt;
    private final ActiveTimeTracker activeTimeTracker;
    private Instant startedAt;
    private Instant restoredAt;
    private Instant finishedAt;
    private GameLifecycleState lifecycleState;

    public GameSession(UUID sessionId, String minigameId, TeamSession teamSession, GameLifecycleState lifecycleState) {
        this(
            sessionId,
            minigameId,
            teamSession,
            Instant.now(),
            lifecycleState,
            new SessionTimingSnapshot(Duration.ZERO, 0L, null),
            null,
            null,
            null
        );
    }

    private GameSession(
        UUID sessionId,
        String minigameId,
        TeamSession teamSession,
        Instant createdAt,
        GameLifecycleState lifecycleState,
        SessionTimingSnapshot timingSnapshot,
        Instant startedAt,
        Instant restoredAt,
        Instant finishedAt
    ) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId");
        this.teamSession = Objects.requireNonNull(teamSession, "teamSession");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.lifecycleState = Objects.requireNonNull(lifecycleState, "lifecycleState");
        this.activeTimeTracker = ActiveTimeTracker.restore(Objects.requireNonNull(timingSnapshot, "timingSnapshot"));
        this.startedAt = startedAt;
        this.restoredAt = restoredAt;
        this.finishedAt = finishedAt;

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Minigame id cannot be blank.");
        }

        this.minigameId = minigameId;
    }

    public static GameSession create(String minigameId, TeamSession teamSession) {
        return new GameSession(UUID.randomUUID(), minigameId, teamSession, GameLifecycleState.WAITING);
    }

    public static GameSession restore(GameSessionSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new GameSession(
            snapshot.sessionId(),
            snapshot.minigameId(),
            TeamSession.restore(snapshot.teamSnapshot()),
            snapshot.createdAt(),
            snapshot.lifecycleState(),
            snapshot.timingSnapshot(),
            snapshot.startedAt(),
            snapshot.restoredAt(),
            snapshot.finishedAt()
        );
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public String getMinigameId() {
        return minigameId;
    }

    public TeamSession getTeamSession() {
        return teamSession;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized GameLifecycleState getLifecycleState() {
        return lifecycleState;
    }

    public synchronized void transitionTo(GameLifecycleState nextState) {
        Objects.requireNonNull(nextState, "nextState");

        if (!lifecycleState.canTransitionTo(nextState)) {
            throw new GameLifecycleException(
                "Cannot transition session '" + sessionId + "' from " + lifecycleState + " to " + nextState + "."
            );
        }

        GameLifecycleState previousState = lifecycleState;
        lifecycleState = nextState;
        recordLifecycleTiming(previousState, nextState);
    }

    public Collection<PlayerSessionState> getRegisteredPlayers() {
        return teamSession.getPlayers();
    }

    public boolean isRegisteredPlayer(UUID playerId) {
        return teamSession.containsPlayer(playerId);
    }

    public Optional<PlayerSessionState> findPlayer(UUID playerId) {
        return teamSession.findPlayer(playerId);
    }

    public synchronized PlayerSessionState requireRegisteredPlayer(UUID playerId) {
        PlayerSessionState playerState = teamSession.requirePlayer(playerId);

        if (playerState.isNotRegistered()) {
            throw new SessionValidationException("Player '" + playerId + "' is not registered for this session.");
        }

        return playerState;
    }

    public synchronized PlayerSessionState disconnectPlayer(UUID playerId) {
        return disconnectPlayer(playerId, null);
    }

    public synchronized PlayerSessionState disconnectPlayer(UUID playerId, PlayerRecoveryState recoveryState) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);

        if (playerState.isDisconnected()) {
            playerState.refreshRecoveryState(recoveryState);
            return playerState;
        }

        playerState.markDisconnected(recoveryState, buildProxyEntityId(playerId));
        return playerState;
    }

    public synchronized PlayerSessionState reconnectPlayer(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);

        if (playerState.isConnected()) {
            return playerState;
        }

        playerState.markReconnected();
        return playerState;
    }

    public synchronized PlayerSessionState markPlayerDead(UUID playerId) {
        return markPlayerDead(playerId, PlayerEliminationCause.ACTIVE_GAMEPLAY);
    }

    public synchronized PlayerSessionState markPlayerDead(UUID playerId, PlayerEliminationCause eliminationCause) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markDead(eliminationCause);
        return playerState;
    }

    public synchronized PlayerSessionState markPlayerProxyDead(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);

        if (playerState.isConnected()) {
            throw new SessionValidationException(
                "Cannot mark proxy death for connected player '" + playerState.getPlayerName() + "'."
            );
        }

        if (playerState.getProxyEntityId() == null) {
            throw new SessionValidationException(
                "Disconnected player '" + playerState.getPlayerName() + "' does not have a tracked proxy."
            );
        }

        playerState.markDead(PlayerEliminationCause.PROXY_DEATH);
        return playerState;
    }

    public synchronized PlayerSessionState markDisconnectedPlayerTimedOut(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);

        if (playerState.isConnected()) {
            throw new SessionValidationException(
                "Cannot time out connected player '" + playerState.getPlayerName() + "'."
            );
        }

        playerState.markDead(PlayerEliminationCause.DISCONNECT_TIMEOUT);
        return playerState;
    }

    public synchronized void preparePlayersForRestore() {
        for (PlayerSessionState playerState : teamSession.getPlayers()) {
            playerState.prepareForSessionRestore(buildProxyEntityId(playerState.getPlayerId()));
        }
    }

    public synchronized Instant getStartedAt() {
        return startedAt;
    }

    public synchronized Instant getLastTickAt() {
        return activeTimeTracker.getLastTickAt();
    }

    public synchronized Instant getRestoredAt() {
        return restoredAt;
    }

    public synchronized Instant getFinishedAt() {
        return finishedAt;
    }

    public synchronized long getTickCount() {
        return activeTimeTracker.getTickCount();
    }

    public synchronized Duration getAccumulatedActiveTime() {
        return activeTimeTracker.getAccumulatedActiveTime();
    }

    public synchronized SessionTimingSnapshot getTimingSnapshot() {
        return activeTimeTracker.snapshot();
    }

    public synchronized void recordTick() {
        if (!lifecycleState.countsAsActiveGameplay()) {
            throw new GameLifecycleException("Session '" + sessionId + "' cannot tick while " + lifecycleState + ".");
        }

        activeTimeTracker.recordTick();
    }

    public synchronized GameSessionSnapshot snapshot() {
        return new GameSessionSnapshot(
            sessionId,
            minigameId,
            teamSession.snapshot(),
            createdAt,
            lifecycleState,
            activeTimeTracker.snapshot(),
            startedAt,
            restoredAt,
            finishedAt
        );
    }

    public synchronized MatchHistoryEntry createHistoryEntry(MatchResult result) {
        Objects.requireNonNull(result, "result");
        return new MatchHistoryEntry(
            sessionId,
            minigameId,
            teamSession.getTeamId(),
            teamSession.getTeamSizeCategory(),
            createParticipantSnapshot(),
            result,
            activeTimeTracker.snapshot().accumulatedActiveTime(),
            finishedAt == null ? Instant.now() : finishedAt
        );
    }

    public synchronized RankingEntry createRankingEntry() {
        return new RankingEntry(
            sessionId,
            minigameId,
            teamSession.getTeamId(),
            teamSession.getTeamSizeCategory(),
            createParticipantSnapshot(),
            activeTimeTracker.snapshot().accumulatedActiveTime(),
            finishedAt == null ? Instant.now() : finishedAt
        );
    }

    public synchronized TeamTimingSnapshot createTeamTimingSnapshot(int completedSessions) {
        return new TeamTimingSnapshot(
            teamSession.getTeamId(),
            teamSession.getTeamSizeCategory(),
            activeTimeTracker.snapshot().accumulatedActiveTime(),
            completedSessions,
            finishedAt == null ? Instant.now() : finishedAt
        );
    }

    private synchronized void recordLifecycleTiming(GameLifecycleState previousState, GameLifecycleState nextState) {
        Instant now = Instant.now();

        if (!previousState.countsAsActiveGameplay() && nextState.countsAsActiveGameplay()) {
            activeTimeTracker.resume();
        } else if (previousState.countsAsActiveGameplay() && !nextState.countsAsActiveGameplay()) {
            activeTimeTracker.pause();
        }

        switch (nextState) {
            case STARTING -> {
                if (startedAt == null) {
                    startedAt = now;
                }
            }
            case RESTORING -> restoredAt = now;
            case FINISHED -> finishedAt = now;
            default -> {
            }
        }
    }

    private List<MatchParticipantSnapshot> createParticipantSnapshot() {
        return teamSession.getPlayers().stream()
            .map(player -> new MatchParticipantSnapshot(player.getPlayerId(), player.getPlayerName()))
            .toList();
    }

    private String buildProxyEntityId(UUID playerId) {
        return "proxy:" + sessionId + ":" + playerId;
    }
}
