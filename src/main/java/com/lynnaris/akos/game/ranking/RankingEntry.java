package com.lynnaris.akos.game.ranking;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.history.MatchParticipantSnapshot;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record RankingEntry(
    UUID sessionId,
    String minigameId,
    UUID teamId,
    TeamSizeCategory teamSizeCategory,
    List<MatchParticipantSnapshot> participants,
    Duration activeGameplayTime,
    Instant recordedAt
) {

    public RankingEntry {
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(teamId, "teamId");
        Objects.requireNonNull(teamSizeCategory, "teamSizeCategory");
        Objects.requireNonNull(activeGameplayTime, "activeGameplayTime");
        Objects.requireNonNull(recordedAt, "recordedAt");
        participants = List.copyOf(participants);

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Ranking minigame id cannot be blank.");
        }

        if (participants.isEmpty()) {
            throw new SessionValidationException("Ranking entries must include at least one participant.");
        }

        if (activeGameplayTime.isNegative()) {
            throw new SessionValidationException("Ranking active gameplay time cannot be negative.");
        }
    }
}
