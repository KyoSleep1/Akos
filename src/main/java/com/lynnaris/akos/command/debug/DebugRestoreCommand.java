package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import java.util.concurrent.CompletableFuture;

final class DebugRestoreCommand extends AbstractAsyncCommand {

    DebugRestoreCommand() {
        super("restore", "Restore a persisted AKOS session");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            AkosCommandSupport.send(context, GameManager.restorePersistedSession()
                .map(session -> "AKOS: restored session " + session.getSessionId() + ".")
                .orElse("AKOS: no persisted session found."));
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
