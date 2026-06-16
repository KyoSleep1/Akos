package com.lynnaris.akos.game.snapshot;

import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.exception.SessionValidationException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record GameSessionSnapshot(
    UUID sessionId,
    String minigameId,
    TeamSessionSnapshot teamSnapshot,
    Instant createdAt,
    GameLifecycleState lifecycleState,
    Instant startedAt,
    Instant lastTickAt,
    Instant restoredAt,
    Instant finishedAt,
    long tickCount
) {

  public GameSessionSnapshot {
    Objects.requireNonNull(sessionId, "sessionId");
    Objects.requireNonNull(teamSnapshot, "teamSnapshot");
    Objects.requireNonNull(createdAt, "createdAt");
    Objects.requireNonNull(lifecycleState, "lifecycleState");

    if (minigameId == null || minigameId.isBlank()) {
      throw new SessionValidationException("Minigame id cannot be blank.");
    }

    if (tickCount < 0) {
      throw new SessionValidationException("Tick count cannot be negative.");
    }
  }
}
