package com.lynnaris.akos.minigame;

import java.util.UUID;

public abstract class AbstractMinigame {

    public void onRegister() {
    }

    public void onSessionCreate() {
    }

    public void onStart() {
    }

    public void onStop() {
    }

    public void onRestore() {
    }

    public void onTick() {
    }

    public void onPlayerDisconnect(UUID playerId) {
    }

    public void onPlayerReconnect(UUID playerId) {
    }

    public void onPlayerDeath(UUID playerId) {
    }

    public void onSessionComplete() {
    }
}
