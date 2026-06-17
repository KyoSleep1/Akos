package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;

final class DebugInspectSessionCommand extends AbstractAsyncCommand {

    DebugInspectSessionCommand() {
        super("inspect-session", "Inspect active AKOS session state");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        AkosCommandSupport.send(context, GameManager.getCurrentSession()
            .map(this::formatSession)
            .orElse("AKOS: no active session. State: " + GameManager.getCurrentState() + "."));
        return AkosCommandSupport.complete();
    }

    private String formatSession(GameSession session) {
        return "AKOS session "
            + session.getSessionId()
            + ": game="
            + session.getMinigameId()
            + ", state="
            + session.getLifecycleState()
            + ", players="
            + session.getRegisteredPlayers().size()
            + ", trackedEntities="
            + session.getTrackedEntities().size()
            + ", restoreTargets="
            + session.getWorldRestoreTargets().size()
            + ", minigameStateKeys="
            + session.getAllMinigameState().keySet()
            + ".";
    }
}
