package com.lynnaris.akos.game.timing;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record TeamTimingSnapshot(
    UUID teamId,
    TeamSizeCategory teamSizeCategory,
    Duration totalAccumulatedActiveTime,
    int completedSessions,
    Instant lastUpdatedAt
) {

    public TeamTimingSnapshot {
        Objects.requireNonNull(teamId, "teamId");
        Objects.requireNonNull(teamSizeCategory, "teamSizeCategory");
        Objects.requireNonNull(totalAccumulatedActiveTime, "totalAccumulatedActiveTime");

        if (totalAccumulatedActiveTime.isNegative()) {
            throw new SessionValidationException("Total accumulated active time cannot be negative.");
        }

        if (completedSessions < 0) {
            throw new SessionValidationException("Completed session count cannot be negative.");
        }
    }
}
