package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

final class AkosDebugCommand extends AbstractCommandCollection {

    AkosDebugCommand() {
        super("debug", "AKOS debug commands");
        addSubCommand(new DebugResetSessionCommand());
        addSubCommand(new DebugResetWorldCommand());
        addSubCommand(new DebugSaveNowCommand());
        addSubCommand(new DebugRestoreCommand());
        addSubCommand(new DebugListGamesCommand());
        addSubCommand(new DebugInspectSessionCommand());
        addSubCommand(new DebugRegisterSaveTargetCommand());
        addSubCommand(new DebugHistoryCommand());
        addSubCommand(new DebugRankingsCommand());
    }
}
