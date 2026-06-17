package com.lynnaris.akos.game.player;

import com.lynnaris.akos.game.exception.SessionValidationException;
import java.time.Instant;
import java.util.UUID;

public record PlayerRecoveryState(
    Instant capturedAt,
    UUID worldId,
    double x,
    double y,
    double z,
    float pitch,
    float yaw,
    float roll,
    float headPitch,
    float headYaw,
    float headRoll,
    String disconnectReason
) {

    public PlayerRecoveryState {
        if (capturedAt == null) {
            throw new SessionValidationException("Recovery state capture time cannot be null.");
        }

        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            throw new SessionValidationException("Recovery state position must contain finite coordinates.");
        }

        if (!Float.isFinite(pitch)
            || !Float.isFinite(yaw)
            || !Float.isFinite(roll)
            || !Float.isFinite(headPitch)
            || !Float.isFinite(headYaw)
            || !Float.isFinite(headRoll)) {
            throw new SessionValidationException("Recovery state rotation must contain finite values.");
        }

        if (disconnectReason != null && disconnectReason.isBlank()) {
            throw new SessionValidationException("Disconnect reason cannot be blank when provided.");
        }
    }
}
