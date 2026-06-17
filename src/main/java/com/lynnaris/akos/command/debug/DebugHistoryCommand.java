package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.command.argument.AkosArgumentTypes;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.history.MatchHistoryEntry;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

final class DebugHistoryCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> gameId;

    DebugHistoryCommand() {
        super("history", "Show AKOS match history for a minigame");
        gameId = withRequiredArg("id", "Registered minigame id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.minigameIds());
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        Collection<MatchHistoryEntry> entries = GameManager.getRunHistory(context.get(gameId));
        AkosCommandSupport.send(context, entries.isEmpty()
            ? "AKOS: no history for " + context.get(gameId) + "."
            : "AKOS: " + context.get(gameId) + " history entries=" + entries.size()
                + ", latest=" + entries.iterator().next().result() + ".");
        return AkosCommandSupport.complete();
    }
}
