package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.command.argument.AkosArgumentTypes;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.ranking.RankingEntry;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

final class DebugRankingsCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> gameId;
    private final RequiredArg<String> category;

    DebugRankingsCommand() {
        super("rankings", "Show AKOS rankings for a minigame and team size");
        gameId = withRequiredArg("id", "Registered minigame id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.minigameIds());
        category = withRequiredArg("category", "Team size category", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.teamSizeCategories());
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            TeamSizeCategory teamSizeCategory = TeamSizeCategory.fromStorageKey(context.get(category));
            Collection<RankingEntry> entries = GameManager.getRanking(context.get(gameId), teamSizeCategory);
            AkosCommandSupport.send(context, entries.isEmpty()
                ? "AKOS: no rankings for " + context.get(gameId) + " " + teamSizeCategory.getStorageKey() + "."
                : "AKOS: " + context.get(gameId) + " " + teamSizeCategory.getStorageKey()
                    + " rankings=" + entries.size()
                    + ", best=" + AkosCommandSupport.formatDuration(entries.iterator().next().activeGameplayTime()) + ".");
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
