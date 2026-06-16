package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.team.TeamSession;
import java.time.Instant;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class GameSession {

    private final UUID sessionId;
    private final String minigameId;
    private final TeamSession teamSession;
    private final Instant createdAt;
    private Instant startedAt;
    private Instant lastTickAt;
    private Instant restoredAt;
    private Instant finishedAt;
    private long tickCount;
    private GameLifecycleState lifecycleState;

    public GameSession(UUID sessionId, String minigameId, TeamSession teamSession, GameLifecycleState lifecycleState) {
        this(sessionId, minigameId, teamSession, Instant.now(), lifecycleState, null, null, null, null, 0L);
    }

    private GameSession(
        UUID sessionId,
        String minigameId,
        TeamSession teamSession,
        Instant createdAt,
        GameLifecycleState lifecycleState,
        Instant startedAt,
        Instant lastTickAt,
        Instant restoredAt,
        Instant finishedAt,
        long tickCount
    ) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId");
        this.teamSession = Objects.requireNonNull(teamSession, "teamSession");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.lifecycleState = Objects.requireNonNull(lifecycleState, "lifecycleState");
        this.startedAt = startedAt;
        this.lastTickAt = lastTickAt;
        this.restoredAt = restoredAt;
        this.finishedAt = finishedAt;
        this.tickCount = tickCount;

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Minigame id cannot be blank.");
        }

        if (tickCount < 0) {
            throw new SessionValidationException("Tick count cannot be negative.");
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
            snapshot.startedAt(),
            snapshot.lastTickAt(),
            snapshot.restoredAt(),
            snapshot.finishedAt(),
            snapshot.tickCount()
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

        lifecycleState = nextState;
        recordLifecycleTiming(nextState);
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
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markDisconnected();
        return playerState;
    }

    public synchronized PlayerSessionState reconnectPlayer(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markReconnected();
        return playerState;
    }

    public synchronized PlayerSessionState markPlayerDead(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markDead();
        return playerState;
    }

    public synchronized Instant getStartedAt() {
        return startedAt;
    }

    public synchronized Instant getLastTickAt() {
        return lastTickAt;
    }

    public synchronized Instant getRestoredAt() {
        return restoredAt;
    }

    public synchronized Instant getFinishedAt() {
        return finishedAt;
    }

    public synchronized long getTickCount() {
        return tickCount;
    }

    public synchronized void recordTick() {
        if (!lifecycleState.countsAsActiveGameplay()) {
            throw new GameLifecycleException("Session '" + sessionId + "' cannot tick while " + lifecycleState + ".");
        }

        tickCount++;
        lastTickAt = Instant.now();
    }

    public synchronized GameSessionSnapshot snapshot() {
        return new GameSessionSnapshot(
            sessionId,
            minigameId,
            teamSession.snapshot(),
            createdAt,
            lifecycleState,
            startedAt,
            lastTickAt,
            restoredAt,
            finishedAt,
            tickCount
        );
    }

    private synchronized void recordLifecycleTiming(GameLifecycleState nextState) {
        Instant now = Instant.now();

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
}
