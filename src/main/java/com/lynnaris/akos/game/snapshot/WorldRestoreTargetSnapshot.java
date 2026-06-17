package com.lynnaris.akos.game.snapshot;

import com.google.gson.JsonElement;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record WorldRestoreTargetSnapshot(
    String targetId,
    String contractId,
    UUID worldId,
    Instant capturedAt,
    JsonElement serializedState
) {

  public WorldRestoreTargetSnapshot {
    if (targetId == null || targetId.isBlank()) {
      throw new SessionValidationException("World restore target id cannot be blank.");
    }

    if (contractId == null || contractId.isBlank()) {
      throw new SessionValidationException("World restore contract id cannot be blank.");
    }

    Objects.requireNonNull(worldId, "worldId");
    Objects.requireNonNull(capturedAt, "capturedAt");
    serializedState = StorageJsonUtil.deepCopy(serializedState);
  }
}
