package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import java.util.concurrent.CompletableFuture;

final class DebugSaveNowCommand extends AbstractAsyncCommand {

    DebugSaveNowCommand() {
        super("save-now", "Persist the active AKOS session");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            GameManager.saveNow();
            AkosCommandSupport.send(context, "AKOS: active session saved.");
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
