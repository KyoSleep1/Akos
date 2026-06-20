package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.CommandUtil;
import com.lynnaris.akos.command.argument.AkosArgumentTypes;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.runtime.GameUtil;
import com.lynnaris.akos.game.team.TeamSession;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

final class GameStartCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> gameId;

    GameStartCommand() {
        super("start", "Start an AKOS minigame");
        gameId = withRequiredArg("id", "Registered minigame id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.minigameIds());
    }

    @Override
    @Nonnull
    protected CompletableFuture<Void> executeAsync(@NonNullDecl CommandContext context) {
        try {
            String requestedGameId = context.get(gameId);
            GameSession session = GameManager.start(requestedGameId, createTeamSession());
            CommandUtil.send(context, "AKOS: started " + session.getMinigameId()
                + " (" + session.getSessionId() + ").");
        } catch (RuntimeException exception) {
            CommandUtil.sendError(context, exception);
        }

        return CommandUtil.complete();
    }

    private TeamSession createTeamSession() {
        return new TeamSession(GameUtil.collectAdventurePlayers());
    }
}
