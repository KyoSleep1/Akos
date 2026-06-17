package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import java.util.concurrent.CompletableFuture;

final class GameReloadCommand extends AbstractAsyncCommand {

    GameReloadCommand() {
        super("reload", "Reload AKOS storage and recover saved state");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            GameSession session = GameManager.reload();
            String suffix = session == null ? "no active session." : "active session " + session.getSessionId() + ".";
            AkosCommandSupport.send(context, "AKOS: reloaded storage, " + suffix);
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
