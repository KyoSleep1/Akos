package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public final class AkosCommand extends AbstractCommandCollection {

    public AkosCommand() {
        super("akos", "AKOS admin commands");
        addSubCommand(new AkosDebugCommand());
    }
}
