package com.lynnaris.akos.game;

import java.util.Objects;

public enum GameLifecycleState {
    IDLE,
    WAITING,
    STARTING,
    RUNNING,
    STOPPING,
    FINISHED,
    RESTORING;

    public boolean canStartNewSession() {
        return this == IDLE || this == FINISHED;
    }

    public boolean countsAsActiveGameplay() {
        return this == RUNNING;
    }

    public boolean isInProgress() {
        return !canStartNewSession();
    }

    public boolean canTransitionTo(GameLifecycleState nextState) {
        Objects.requireNonNull(nextState, "nextState");

        if (this == nextState) {
            return true;
        }

        return switch (this) {
            case IDLE -> nextState == WAITING || nextState == RESTORING;
            case WAITING -> nextState == STARTING || nextState == STOPPING || nextState == FINISHED || nextState == RESTORING;
            case STARTING -> nextState == RUNNING || nextState == STOPPING || nextState == FINISHED || nextState == RESTORING;
            case RUNNING -> nextState == STOPPING || nextState == FINISHED || nextState == RESTORING;
            case STOPPING -> nextState == FINISHED || nextState == RESTORING;
            case FINISHED -> nextState == WAITING || nextState == RESTORING;
            case RESTORING -> nextState != IDLE;
        };
    }
}
