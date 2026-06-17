package com.lynnaris.akos.command;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.command.debug.AkosCommand;
import com.lynnaris.akos.command.game.GameCommand;
import java.util.Objects;

public final class AkosCommandRegistrar {

    private AkosCommandRegistrar() {
    }

    public static void register(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getCommandRegistry().registerCommand(new GameCommand());
        plugin.getCommandRegistry().registerCommand(new AkosCommand());
    }
}
