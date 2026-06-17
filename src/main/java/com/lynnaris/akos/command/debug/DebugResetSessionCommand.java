package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import java.util.concurrent.CompletableFuture;

final class DebugResetSessionCommand extends AbstractAsyncCommand {

    DebugResetSessionCommand() {
        super("reset-session", "Force reset AKOS session state");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        GameManager.debugResetSession();
        AkosCommandSupport.send(context, "AKOS: active session reset.");
        return AkosCommandSupport.complete();
    }
}
