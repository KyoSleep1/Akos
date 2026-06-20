package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public final class AdminCommand extends AbstractCommandCollection {

    public AdminCommand() {
        super("akos", "AKOS admin commands");
        addSubCommand(new DebugCommand());
    }
}
