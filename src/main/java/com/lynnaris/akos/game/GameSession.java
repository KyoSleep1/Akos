package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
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
    private GameLifecycleState lifecycleState;

    public GameSession(UUID sessionId, String minigameId, TeamSession teamSession, GameLifecycleState lifecycleState) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId");
        this.teamSession = Objects.requireNonNull(teamSession, "teamSession");
        this.lifecycleState = Objects.requireNonNull(lifecycleState, "lifecycleState");
        this.createdAt = Instant.now();

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Minigame id cannot be blank.");
        }

        this.minigameId = minigameId;
    }

    public static GameSession create(String minigameId, TeamSession teamSession) {
        return new GameSession(UUID.randomUUID(), minigameId, teamSession, GameLifecycleState.WAITING);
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

    public GameLifecycleState getLifecycleState() {
        return lifecycleState;
    }

    public void transitionTo(GameLifecycleState nextState) {
        Objects.requireNonNull(nextState, "nextState");

        if (!lifecycleState.canTransitionTo(nextState)) {
            throw new GameLifecycleException(
                "Cannot transition session '" + sessionId + "' from " + lifecycleState + " to " + nextState + "."
            );
        }

        lifecycleState = nextState;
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

    public PlayerSessionState requireRegisteredPlayer(UUID playerId) {
        PlayerSessionState playerState = teamSession.requirePlayer(playerId);

        if (playerState.isNotRegistered()) {
            throw new SessionValidationException("Player '" + playerId + "' is not registered for this session.");
        }

        return playerState;
    }

    public PlayerSessionState disconnectPlayer(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markDisconnected();
        return playerState;
    }

    public PlayerSessionState reconnectPlayer(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markReconnected();
        return playerState;
    }

    public PlayerSessionState markPlayerDead(UUID playerId) {
        PlayerSessionState playerState = requireRegisteredPlayer(playerId);
        playerState.markDead();
        return playerState;
    }
}
