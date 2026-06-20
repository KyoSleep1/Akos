package com.lynnaris.akos.command.debug;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

final class DebugCommand extends AbstractCommandCollection {

    DebugCommand() {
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
        addSubCommand(new DebugCompleteCommand());
        addSubCommand(new DebugFailCommand());
        addSubCommand(new DebugTimeoutCommand());
        addSubCommand(new DebugSetStateCommand());
    }
}
