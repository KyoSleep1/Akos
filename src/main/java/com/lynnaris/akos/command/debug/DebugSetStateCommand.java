package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

final class DebugSetStateCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> state;

    DebugSetStateCommand() {
        super("set-state", "Transition the active AKOS session to a lifecycle state");
        state = withRequiredArg("state", "Lifecycle state", ArgTypes.STRING);
    }

    @Override
    @Nonnull
    protected CompletableFuture<Void> executeAsync(@NonNullDecl CommandContext context) {
        try {
            GameLifecycleState nextState = GameLifecycleState.valueOf(context.get(state)
                .toUpperCase(Locale.ROOT));
            GameSession session = GameManager.debugSetState(nextState);
            CommandUtil.send(context, "AKOS: session " + session.getSessionId()
                + " state is now " + nextState + ".");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }
}
