package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.command.argument.AkosArgumentTypes;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.team.TeamSession;
import java.util.List;
import java.util.concurrent.CompletableFuture;

final class GameStartCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> gameId;

    GameStartCommand() {
        super("start", "Start an AKOS minigame");
        gameId = withRequiredArg("id", "Registered minigame id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.minigameIds());
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        if (!context.isPlayer()) {
            AkosCommandSupport.send(context, "AKOS: /game start currently starts a solo run and must be used by a player.");
            return AkosCommandSupport.complete();
        }

        try {
            PlayerSessionState player = PlayerSessionState.registered(
                context.sender().getUuid(),
                context.sender().getUsername()
            );
            GameSession session = GameManager.start(context.get(gameId), new TeamSession(List.of(player)));
            AkosCommandSupport.send(context, "AKOS: started " + session.getMinigameId() + " (" + session.getSessionId() + ").");
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
