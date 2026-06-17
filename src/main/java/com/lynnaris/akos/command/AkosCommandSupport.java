package com.lynnaris.akos.command;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class AkosCommandSupport {

    private AkosCommandSupport() {
    }

    public static CompletableFuture<Void> complete() {
        return CompletableFuture.completedFuture(null);
    }

    public static void send(CommandContext context, String message) {
        context.sendMessage(Message.raw(message));
    }

    public static void sendError(CommandContext context, RuntimeException exception) {
        send(context, "AKOS: " + exception.getMessage());
    }

    public static String formatDuration(Duration duration) {
        long seconds = duration.toSeconds();
        long minutes = seconds / 60L;
        long remainingSeconds = seconds % 60L;
        return minutes + "m " + remainingSeconds + "s";
    }
}
