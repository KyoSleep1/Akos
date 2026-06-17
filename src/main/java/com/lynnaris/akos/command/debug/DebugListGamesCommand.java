package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.minigame.MinigameDefinition;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

final class DebugListGamesCommand extends AbstractAsyncCommand {

    DebugListGamesCommand() {
        super("list-games", "List registered AKOS minigames");
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        String ids = GameManager.getRegisteredGames().stream()
            .map(MinigameDefinition::id)
            .collect(Collectors.joining(", "));
        AkosCommandSupport.send(context, ids.isBlank() ? "AKOS: no registered games." : "AKOS games: " + ids + ".");
        return AkosCommandSupport.complete();
    }
}
