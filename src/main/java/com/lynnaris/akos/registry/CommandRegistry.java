package com.lynnaris.akos.registry;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.command.debug.AdminCommand;
import com.lynnaris.akos.command.game.GameCommand;
import java.util.Objects;

public class CommandRegistry {

  public static void init(AkosPlugin plugin) {
    Objects.requireNonNull(plugin, "plugin");
    plugin.getCommandRegistry().registerCommand(new GameCommand());
    plugin.getCommandRegistry().registerCommand(new AdminCommand());
  }

}
