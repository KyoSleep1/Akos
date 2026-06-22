package com.lynnaris.akos.minigame.infested;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.history.MatchResult;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.minigame.AbstractMinigame;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.system.InfestedSystem;
import java.util.concurrent.atomic.AtomicBoolean;

public final class InfestedMinigame extends AbstractMinigame {

    public static final String ID = "infested";
    private static final AtomicBoolean BUILT = new AtomicBoolean(false);

    public static InfestedMinigame build() {
        if (BUILT.compareAndSet(false, true)) {
            InfestedRegistry.registerSystems(AkosPlugin.getInstance());
        }

        return new InfestedMinigame();
    }

    @Override
    public void onSessionCreate(GameSession session) {
        InfestedSystem.validateStartReadiness();
        InfestedState.getOrCreate(session).save(session);
    }

    @Override
    public void onStart(GameSession session) {
        InfestedState state = InfestedState.load(session);
        InfestedSystem.startSession(session, state);
    }

    @Override
    public void onStop(GameSession session) {
        InfestedState state = InfestedState.load(session);
        InfestedSystem.stopSession(session, state);

        if (!state.isCompletionTriggered()) {
            InfestedSystem.returnPlayersToSpawn(session);
        }
    }

    @Override
    public void onRestore(GameSession session) {
        InfestedState state = InfestedState.load(session);
        InfestedSystem.validateStartReadiness();
        InfestedSystem.restoreSession(session, state);
    }

    @Override
    public void onTick(GameSession session) {
        if (session.getTickCount() % 20L != 0L) {
            return;
        }

        InfestedState state = InfestedState.load(session);

        if (!state.isFailureTriggered() && !state.isCompletionTriggered()) {
            InfestedSystem.refreshSessionHudAndMovement(session, state);
        }
    }

    @Override
    public void onPlayerReconnect(GameSession session, PlayerSessionState playerState) {
        InfestedState state = InfestedState.load(session);
        InfestedSystem.teleportReconnectedPlayer(session, state, playerState);
    }

    @Override
    public void onPlayerDeath(GameSession session, PlayerSessionState playerState) {
        InfestedState state = InfestedState.load(session);
        state.setZoneTwoPresence(playerState.getPlayerId(), false);
        state.setFinalPresence(playerState.getPlayerId(), false);

        if (session.getRegisteredPlayers().stream().allMatch(PlayerSessionState::isDead)) {
            if (state.markFailureTriggered()) {
                state.save(session);
                InfestedSystem.sendFailureMessage(session);
            }

            GameManager.complete(MatchResult.FAILED);
            return;
        }

        state.save(session);
    }

    @Override
    public boolean acceptsCompletionTrigger(GameSession session, String triggerId) {
        InfestedState state = InfestedState.load(session);
        return state.isVisceralDoorOpened() && InfestedSystem.isAllowedCompletionTrigger(triggerId);
    }

    @Override
    public void onCompletionTriggerAccepted(GameSession session, String triggerId) {
        InfestedState state = InfestedState.load(session);
        state.markCompletionTriggered(triggerId, session.getAccumulatedActiveTime().toSeconds());
        state.save(session);
        InfestedSystem.sendCompletionMessage(session);
    }

    @Override
    public void onTimeout(GameSession session) {
        InfestedState state = InfestedState.load(session);

        if (state.markFailureTriggered()) {
            state.save(session);
            InfestedSystem.sendFailureMessage(session);
        }

        InfestedSystem.killAliveRegisteredPlayers(session);
    }
}
