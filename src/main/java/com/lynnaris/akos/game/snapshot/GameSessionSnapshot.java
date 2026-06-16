package com.lynnaris.akos.game.snapshot;

import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.timing.SessionTimingSnapshot;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record GameSessionSnapshot(
    UUID sessionId,
    String minigameId,
    TeamSessionSnapshot teamSnapshot,
    Instant createdAt,
    GameLifecycleState lifecycleState,
    SessionTimingSnapshot timingSnapshot,
    Instant startedAt,
    Instant restoredAt,
    Instant finishedAt
) {

  public GameSessionSnapshot {
    Objects.requireNonNull(sessionId, "sessionId");
    Objects.requireNonNull(teamSnapshot, "teamSnapshot");
    Objects.requireNonNull(createdAt, "createdAt");
    Objects.requireNonNull(lifecycleState, "lifecycleState");
    Objects.requireNonNull(timingSnapshot, "timingSnapshot");

    if (minigameId == null || minigameId.isBlank()) {
      throw new SessionValidationException("Minigame id cannot be blank.");
    }
  }
}
