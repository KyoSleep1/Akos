package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.registry.MinigameRegistry;
import com.lynnaris.akos.game.team.TeamSession;
import com.lynnaris.akos.minigame.AbstractMinigame;
import com.lynnaris.akos.minigame.MinigameDefinition;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

public final class GameManager {

    private final MinigameRegistry registry;
    private GameLifecycleState currentState = GameLifecycleState.IDLE;
    private GameSession currentSession;
    private AbstractMinigame activeMinigame;

    public GameManager(MinigameRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    public void register(MinigameDefinition definition) {
        registry.register(definition);
        definition.create().onRegister();
    }

    public GameSession start(String gameId, TeamSession teamSession) {
        requireStartable();

        AbstractMinigame minigame = registry.get(gameId).create();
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
            resetActiveState(GameLifecycleState.IDLE);
            throw exception;
        }
    }

    public GameSession stop() {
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

    public GameSession restoreActiveSession(GameSession session) {
        requireStartable();
        Objects.requireNonNull(session, "session");

        GameLifecycleState restoredState = session.getLifecycleState();

        if (restoredState.canStartNewSession() || restoredState == GameLifecycleState.RESTORING) {
            throw new GameLifecycleException("Only interrupted sessions can be restored.");
        }

        AbstractMinigame minigame = registry.get(session.getMinigameId()).create();

        try {
            activeMinigame = minigame;
            currentSession = session;

            session.transitionTo(GameLifecycleState.RESTORING);
            currentState = session.getLifecycleState();

            minigame.onRestore(session);

            transitionCurrentSession(restoredState);
            return session;
        } catch (RuntimeException exception) {
            resetActiveState(GameLifecycleState.IDLE);
            throw exception;
        }
    }

    public PlayerSessionState disconnectPlayer(java.util.UUID playerId) {
        GameSession session = requireActiveSession();
        PlayerSessionState playerState = session.disconnectPlayer(playerId);
        activeMinigame.onPlayerDisconnect(session, playerState);
        return playerState;
    }

    public PlayerSessionState reconnectPlayer(java.util.UUID playerId) {
        GameSession session = requireActiveSession();
        PlayerSessionState playerState = session.reconnectPlayer(playerId);
        activeMinigame.onPlayerReconnect(session, playerState);
        return playerState;
    }

    public PlayerSessionState markPlayerDead(java.util.UUID playerId) {
        GameSession session = requireActiveSession();
        PlayerSessionState playerState = session.markPlayerDead(playerId);
        activeMinigame.onPlayerDeath(session, playerState);
        return playerState;
    }

    public Optional<String> getCurrentGameId() {
        return getCurrentSession().map(GameSession::getMinigameId);
    }

    public Optional<GameSession> getCurrentSession() {
        return Optional.ofNullable(currentSession);
    }

    public GameLifecycleState getCurrentState() {
        return currentState;
    }

    public boolean isRunning() {
        return currentState == GameLifecycleState.RUNNING;
    }

    public Collection<MinigameDefinition> getRegisteredGames() {
        return registry.getAll();
    }

    private void requireStartable() {
        if (!currentState.canStartNewSession()) {
            throw new GameLifecycleException(
                "Cannot start a new minigame while the current state is " + currentState + "."
            );
        }
    }

    private GameSession requireActiveSession() {
        if (activeMinigame == null || currentSession == null || currentState.canStartNewSession()) {
            throw new GameLifecycleException("There is no active session to update.");
        }

        return currentSession;
    }

    private void transitionCurrentSession(GameLifecycleState nextState) {
        if (currentSession == null) {
            throw new GameLifecycleException("There is no current session to transition.");
        }

        currentSession.transitionTo(nextState);
        currentState = currentSession.getLifecycleState();
    }

    private void resetActiveState(GameLifecycleState state) {
        activeMinigame = null;
        currentSession = null;
        currentState = state;
    }
}
