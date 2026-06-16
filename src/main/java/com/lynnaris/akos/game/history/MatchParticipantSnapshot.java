package com.lynnaris.akos.game.history;

import com.lynnaris.akos.game.exception.SessionValidationException;
import java.util.Objects;
import java.util.UUID;

public record MatchParticipantSnapshot(UUID playerId, String playerName) {

    public MatchParticipantSnapshot {
        Objects.requireNonNull(playerId, "playerId");

        if (playerName == null || playerName.isBlank()) {
            throw new SessionValidationException("Match participant name cannot be blank.");
        }
    }
}
