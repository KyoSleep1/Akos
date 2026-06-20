package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

final class DebugFailCommand extends AbstractAsyncCommand {

    private final OptionalArg<String> reason;

    DebugFailCommand() {
        super("fail", "Fail the active AKOS minigame");
        reason = withOptionalArg("reason", "Debug failure reason", ArgTypes.STRING);
    }

    @Override
    @Nonnull
    protected CompletableFuture<Void> executeAsync(@NonNullDecl CommandContext context) {
        try {
            String failureReason = reason.provided(context) ? reason.get(context) : "debug";
            GameSession session = GameManager.failActiveMinigame(failureReason);
            CommandUtil.send(context, "AKOS: failed " + session.getMinigameId() + ".");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }
}
