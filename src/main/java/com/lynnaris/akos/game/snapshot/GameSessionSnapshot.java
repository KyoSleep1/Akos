package com.lynnaris.akos.game.snapshot;

import com.google.gson.JsonElement;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import com.lynnaris.akos.game.timing.SessionTimingSnapshot;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    List<TrackedEntitySnapshot> trackedEntities,
    List<WorldRestoreTargetSnapshot> worldRestoreTargets,
    Map<String, JsonElement> minigameState,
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
    trackedEntities = copyTrackedEntities(trackedEntities);
    worldRestoreTargets = copyWorldRestoreTargets(worldRestoreTargets);
    minigameState = copyMinigameState(minigameState);

    if (minigameId == null || minigameId.isBlank()) {
      throw new SessionValidationException("Minigame id cannot be blank.");
    }
  }

  private static List<TrackedEntitySnapshot> copyTrackedEntities(List<TrackedEntitySnapshot> trackedEntities) {
    if (trackedEntities == null || trackedEntities.isEmpty()) {
      return List.of();
    }

    return List.copyOf(trackedEntities);
  }

  private static List<WorldRestoreTargetSnapshot> copyWorldRestoreTargets(
      List<WorldRestoreTargetSnapshot> worldRestoreTargets
  ) {
    if (worldRestoreTargets == null || worldRestoreTargets.isEmpty()) {
      return List.of();
    }

    return List.copyOf(worldRestoreTargets);
  }

  private static Map<String, JsonElement> copyMinigameState(Map<String, JsonElement> minigameState) {
    if (minigameState == null || minigameState.isEmpty()) {
      return Map.of();
    }

    Map<String, JsonElement> copiedState = new LinkedHashMap<>();

    for (Map.Entry<String, JsonElement> entry : minigameState.entrySet()) {
      String key = entry.getKey();

      if (key == null || key.isBlank()) {
        throw new SessionValidationException("Minigame state key cannot be blank.");
      }

      copiedState.put(key, StorageJsonUtil.deepCopy(entry.getValue()));
    }

    return Collections.unmodifiableMap(copiedState);
  }
}
