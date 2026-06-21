package com.lynnaris.akos.minigame.visceral;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.history.MatchResult;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.minigame.AbstractMinigame;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyConfig;
import com.lynnaris.akos.minigame.visceral.system.VisceralKeySystem;
import com.lynnaris.akos.minigame.visceral.state.VisceralKeyState;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VisceralKeyMinigame extends AbstractMinigame {

    public static final String ID = "visceral_key";
    private static final AtomicBoolean BUILT = new AtomicBoolean(false);
    private final VisceralKeyConfig config = VisceralKeyConfig.defaults();

    public static VisceralKeyMinigame build() {
        if (BUILT.compareAndSet(false, true)) {
            VisceralKeyRegistry.registerSystems(AkosPlugin.getInstance());
        }

        return new VisceralKeyMinigame();
    }

    @Override
    public void onSessionCreate(GameSession session) {
        VisceralKeySystem.validateStartReadiness(config);
        VisceralKeyState.getOrCreate(session, config).save(session);
    }

    @Override
    public void onStart(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeySystem.startSession(session, state, config);
        VisceralKeySystem.sendToRegisteredPlayers(
            session,
            "Cut open bodies with Knife, collect Brain/Heart/Lungs/Stomach, and feed the door."
        );
    }

    @Override
    public void onStop(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeySystem.stopSession(session, state, config);

        if (!state.isCompletionTriggered()) {
            VisceralKeySystem.returnPlayersToSpawn(session);
        }
    }

    @Override
    public void onRestore(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);
        VisceralKeySystem.validateStartReadiness(config);
        VisceralKeySystem.restoreSession(session, state, config);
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
            VisceralKeySystem.warnRegisteredPlayers(session, (int) remainingSeconds);
        }

        if (activeTime.compareTo(config.timeLimit()) >= 0) {
            onTimeout(session);
            GameManager.complete(MatchResult.FAILED);
        }
    }

    @Override
    public void onPlayerReconnect(GameSession session, PlayerSessionState playerState) {
        VisceralKeySystem.teleportReconnectedPlayer(playerState, config);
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
        return state.isDoorOpened() && VisceralKeySystem.isAllowedCompletionTrigger(triggerId, config);
    }

    @Override
    public void onCompletionTriggerAccepted(GameSession session, String triggerId) {
        VisceralKeyState state = VisceralKeyState.load(session);
        state.markCompletionTriggered(triggerId, session.getAccumulatedActiveTime().toSeconds());
        state.save(session);
        VisceralKeySystem.sendToRegisteredPlayers(session, "Visceral Key complete. Move.");
    }

    @Override
    public void onTimeout(GameSession session) {
        VisceralKeyState state = VisceralKeyState.load(session);

        if (state.markFailureTriggered()) {
            state.save(session);
            VisceralKeySystem.sendToRegisteredPlayers(
                session,
                "Time ran out. The monster destroys this section."
            );
        }

        VisceralKeySystem.killAliveRegisteredPlayers(session);
    }
}
