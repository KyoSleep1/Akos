package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;

final class GameStopCommand extends AbstractAsyncCommand {

    GameStopCommand() {
        super("stop", "Stop the active AKOS minigame");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            GameSession session = GameManager.stop();
            CommandUtil.send(context, "AKOS: stopped " + session.getMinigameId() + " (" + session.getSessionId() + ").");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }
}
