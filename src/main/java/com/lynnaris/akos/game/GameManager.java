package com.lynnaris.akos.game;

import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.registry.MinigameRegistry;
import com.lynnaris.akos.minigame.AbstractMinigame;
import com.lynnaris.akos.minigame.MinigameDefinition;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

public final class GameManager {

    private final MinigameRegistry registry;
    private GameLifecycleState currentState = GameLifecycleState.IDLE;
    private String currentGameId;
    private AbstractMinigame activeMinigame;

    public GameManager(MinigameRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    public void register(MinigameDefinition definition) {
        registry.register(definition);
        definition.create().onRegister();
    }

    public AbstractMinigame start(String gameId) {
        requireStartable();

        AbstractMinigame minigame = registry.get(gameId).create();

        try {
            activeMinigame = minigame;
            currentGameId = gameId;

            currentState = GameLifecycleState.WAITING;
            minigame.onSessionCreate();

            currentState = GameLifecycleState.STARTING;
            minigame.onStart();

            currentState = GameLifecycleState.RUNNING;
            return minigame;
        } catch (RuntimeException exception) {
            resetActiveState(GameLifecycleState.IDLE);
            throw exception;
        }
    }

    public void stop() {
        if (activeMinigame == null || currentState.canStartNewSession()) {
            throw new GameLifecycleException("There is no active minigame to stop.");
        }

        currentState = GameLifecycleState.STOPPING;

        try {
            activeMinigame.onStop();
            currentState = GameLifecycleState.FINISHED;
            activeMinigame.onSessionComplete();
        } finally {
            activeMinigame = null;
            currentGameId = null;
        }
    }

    public Optional<String> getCurrentGameId() {
        return Optional.ofNullable(currentGameId);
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

    private void resetActiveState(GameLifecycleState state) {
        activeMinigame = null;
        currentGameId = null;
        currentState = state;
    }
}
