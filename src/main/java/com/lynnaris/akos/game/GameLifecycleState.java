package com.lynnaris.akos.game;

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
}
