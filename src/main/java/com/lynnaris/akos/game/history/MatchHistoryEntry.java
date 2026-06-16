package com.lynnaris.akos.game.history;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record MatchHistoryEntry(
    UUID sessionId,
    String minigameId,
    UUID teamId,
    TeamSizeCategory teamSizeCategory,
    List<MatchParticipantSnapshot> participants,
    MatchResult result,
    Duration activeGameplayTime,
    Instant recordedAt
) {

    public MatchHistoryEntry {
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(teamId, "teamId");
        Objects.requireNonNull(teamSizeCategory, "teamSizeCategory");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(activeGameplayTime, "activeGameplayTime");
        Objects.requireNonNull(recordedAt, "recordedAt");
        participants = List.copyOf(participants);

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Match history minigame id cannot be blank.");
        }

        if (participants.isEmpty()) {
            throw new SessionValidationException("Match history must include at least one participant.");
        }

        if (activeGameplayTime.isNegative()) {
            throw new SessionValidationException("Match active gameplay time cannot be negative.");
        }
    }
}
