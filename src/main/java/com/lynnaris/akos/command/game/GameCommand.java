package com.lynnaris.akos.command.game;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public final class GameCommand extends AbstractCommandCollection {

    public GameCommand() {
        super("game", "AKOS game commands");
        addSubCommand(new GameStartCommand());
        addSubCommand(new GameStopCommand());
        addSubCommand(new GameStatusCommand());
        addSubCommand(new GameReloadCommand());
    }
}
