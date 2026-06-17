package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import java.util.concurrent.CompletableFuture;

final class DebugResetWorldCommand extends AbstractAsyncCommand {

    DebugResetWorldCommand() {
        super("reset-world", "Clear AKOS tracked world state");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            GameManager.debugResetWorldState();
            AkosCommandSupport.send(context, "AKOS: tracked world state reset.");
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
