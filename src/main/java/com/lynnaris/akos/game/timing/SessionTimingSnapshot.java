package com.lynnaris.akos.game.timing;

import com.lynnaris.akos.game.exception.SessionValidationException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record SessionTimingSnapshot(
    Duration accumulatedActiveTime,
    long tickCount,
    Instant lastTickAt
) {

    public SessionTimingSnapshot {
        Objects.requireNonNull(accumulatedActiveTime, "accumulatedActiveTime");

        if (accumulatedActiveTime.isNegative()) {
            throw new SessionValidationException("Accumulated active time cannot be negative.");
        }

        if (tickCount < 0) {
            throw new SessionValidationException("Tick count cannot be negative.");
        }
    }
}
