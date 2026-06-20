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

final class DebugCompleteCommand extends AbstractAsyncCommand {

    private final OptionalArg<String> triggerId;

    DebugCompleteCommand() {
        super("complete", "Complete the active AKOS minigame through the trigger API");
        triggerId = withOptionalArg("trigger", "Trigger id", ArgTypes.STRING);
    }

    @Override
    @Nonnull
    protected CompletableFuture<Void> executeAsync(@NonNullDecl CommandContext context) {
        try {
            String trigger = triggerId.provided(context) ? triggerId.get(context) : "debug:complete";
            GameSession session = GameManager.completeActiveMinigame(trigger);
            CommandUtil.send(context, "AKOS: completed " + session.getMinigameId()
                + " via " + trigger + ".");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }
}
