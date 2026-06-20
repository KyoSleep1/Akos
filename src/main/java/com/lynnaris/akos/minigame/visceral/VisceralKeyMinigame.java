package com.lynnaris.akos.minigame.visceral;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.history.MatchResult;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.minigame.AbstractMinigame;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VisceralKeyMinigame extends AbstractMinigame {

    public static final String ID = "visceral_key";
    private static final AtomicBoolean BUILT = new AtomicBoolean(false);
    private final VisceralKeyConfig config = VisceralKeyConfig.defaults();

    public static VisceralKeyMinigame build() {
        if (BUILT.compareAndSet(false, true)) {
            VisceralKeyRuntimeUtil.registerSystems(AkosPlugin.getInstance());
        }

        return new VisceralKeyMinigame();
    }

    @Override
    public void onSessionCreate(GameSession session) {
        VisceralKeyRuntimeUtil.validateStartReadiness(config);
        VisceralKeyState.getOrCreate(session, config).save(session);
    }

    @Override
    public void onStart(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeyRuntimeUtil.startSession(session, state, config);
        VisceralKeyRuntimeUtil.sendToRegisteredPlayers(
            session,
            "AKOS: cut open bodies with Knife, collect Brain/Heart/Lungs/Liver, and feed the door."
        );
    }

    @Override
    public void onStop(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeyRuntimeUtil.stopSession(session, state, config);

        if (!state.isCompletionTriggered()) {
            VisceralKeyRuntimeUtil.returnPlayersToSpawn(session);
        }
    }

    @Override
    public void onRestore(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeyRuntimeUtil.validateStartReadiness(config);
        VisceralKeyRuntimeUtil.restoreSession(session, state, config);
    }

    @Override
    public void onTick(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);

        if (state.isFailureTriggered() || state.isCompletionTriggered()) {
            return;
        }

        Duration activeTime = session.getAccumulatedActiveTime();
        long remainingSeconds = Math.max(0L, config.timeLimit().minus(activeTime).toSeconds());

        if (remainingSeconds > 0L
            && config.warningSeconds().contains((int) remainingSeconds)
            && state.markWarningSent((int) remainingSeconds)) {
            state.save(session);
            VisceralKeyRuntimeUtil.warnRegisteredPlayers(session, (int) remainingSeconds);
        }

        if (activeTime.compareTo(config.timeLimit()) >= 0) {
            onTimeout(session);
            GameManager.complete(MatchResult.FAILED);
        }
    }

    @Override
    public void onPlayerReconnect(GameSession session, PlayerSessionState playerState) {
        VisceralKeyRuntimeUtil.teleportReconnectedPlayer(playerState, config);
    }

    @Override
    public void onPlayerDeath(GameSession session, PlayerSessionState playerState) {
        if (session.getRegisteredPlayers().stream().allMatch(PlayerSessionState::isDead)) {
            VisceralKeyState state = VisceralKeyState.load(session);

            if (state.markFailureTriggered()) {
                state.save(session);
            }

            GameManager.complete(MatchResult.FAILED);
        }
    }

    @Override
    public boolean acceptsCompletionTrigger(GameSession session, String triggerId) {
        VisceralKeyState state = VisceralKeyState.load(session);
        return state.isDoorOpened() && VisceralKeyRuntimeUtil.isAllowedCompletionTrigger(triggerId, config);
    }

    @Override
    public void onCompletionTriggerAccepted(GameSession session, String triggerId) {
        VisceralKeyState state = VisceralKeyState.load(session);
        state.markCompletionTriggered(triggerId, session.getAccumulatedActiveTime().toSeconds());
        state.save(session);
        VisceralKeyRuntimeUtil.sendToRegisteredPlayers(session, "AKOS: Visceral Key complete. Move.");
    }

    @Override
    public void onTimeout(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);

        if (state.markFailureTriggered()) {
            state.save(session);
            VisceralKeyRuntimeUtil.sendToRegisteredPlayers(
                session,
                "AKOS: time ran out. The monster destroys this section."
            );
        }

        VisceralKeyRuntimeUtil.killAliveRegisteredPlayers(session);
    }
}
