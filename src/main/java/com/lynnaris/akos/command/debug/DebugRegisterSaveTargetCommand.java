package com.lynnaris.akos.command.debug;

import com.google.gson.JsonObject;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.lynnaris.akos.command.AkosCommandSupport;
import com.lynnaris.akos.command.argument.AkosArgumentTypes;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.world.WorldRestoreTarget;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

final class DebugRegisterSaveTargetCommand extends AbstractAsyncCommand {

    private final RequiredArg<String> targetId;
    private final RequiredArg<String> contractId;
    private final RequiredArg<String> worldId;

    DebugRegisterSaveTargetCommand() {
        super("register-save-target", "Register an AKOS world save target");
        targetId = withRequiredArg("target-id", "World restore target id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.activeWorldRestoreTargetIds());
        contractId = withRequiredArg("contract-id", "World restore contract id", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.activeWorldRestoreContractIds());
        worldId = withRequiredArg("world-id", "World UUID", ArgTypes.STRING)
            .withSuggestionOverride(AkosArgumentTypes.activeWorldIds());
    }

    @Override
    protected CompletableFuture<Void> executeAsync(CommandContext context) {
        try {
            JsonObject state = new JsonObject();
            state.addProperty("source", "command");
            state.addProperty("registeredBy", context.sender().getUsername());
            state.addProperty("registeredAt", Instant.now().toString());

            WorldRestoreTarget target = new WorldRestoreTarget(
                context.get(targetId),
                context.get(contractId),
                UUID.fromString(context.get(worldId)),
                Instant.now(),
                state
            );
            GameManager.registerSaveTarget(target);
            AkosCommandSupport.send(context, "AKOS: registered save target " + target.getTargetId() + ".");
        } catch (RuntimeException exception) {
            AkosCommandSupport.sendError(context, exception);
        }

        return AkosCommandSupport.complete();
    }
}
