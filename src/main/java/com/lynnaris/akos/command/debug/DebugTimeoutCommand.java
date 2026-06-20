package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

final class DebugTimeoutCommand extends AbstractAsyncCommand {

    DebugTimeoutCommand() {
        super("timeout", "Trigger the active AKOS minigame timeout flow");
    }

    @Override
    @Nonnull
    protected CompletableFuture<Void> executeAsync(@NonNullDecl CommandContext context) {
        try {
            GameSession session = GameManager.timeoutActiveMinigame();
            CommandUtil.send(context, "AKOS: timed out " + session.getMinigameId() + ".");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }
}
