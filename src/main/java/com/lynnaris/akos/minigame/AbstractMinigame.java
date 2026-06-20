package com.lynnaris.akos.minigame;

import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;

public abstract class AbstractMinigame {

    public void onRegister() {
    }

    public void onSessionCreate(GameSession session) {
    }

    public void onStart(GameSession session) {
    }

    public void onStop(GameSession session) {
    }

    public void onRestore(GameSession session) {
    }

    public void onTick(GameSession session) {
    }

    public void onPlayerDisconnect(GameSession session, PlayerSessionState playerState) {
    }

    public void onPlayerReconnect(GameSession session, PlayerSessionState playerState) {
    }

    public void onPlayerDeath(GameSession session, PlayerSessionState playerState) {
    }

    public void onSessionComplete(GameSession session) {
    }

    public boolean acceptsCompletionTrigger(GameSession session, String triggerId) {
        return true;
    }

    public void onCompletionTriggerAccepted(GameSession session, String triggerId) {
    }

    public void onTimeout(GameSession session) {
    }
}
