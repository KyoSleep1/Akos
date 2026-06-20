package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;

final class GameStatusCommand extends AbstractAsyncCommand {

    GameStatusCommand() {
        super("status", "Show the active AKOS game status");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        CommandUtil.send(context, GameManager.getCurrentSession()
            .map(this::formatSession)
            .orElse("AKOS: no active session. State: " + GameManager.getCurrentState() + "."));
        return CommandUtil.complete();
    }

    private String formatSession(GameSession session) {
        return "AKOS: "
            + session.getMinigameId()
            + " / "
            + session.getLifecycleState()
            + " / players "
            + session.getRegisteredPlayers().size()
            + " / active time "
            + CommandUtil.formatDuration(session.getAccumulatedActiveTime())
            + ".";
    }
}
