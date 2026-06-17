package com.lynnaris.akos.game.snapshot;

import com.google.gson.JsonElement;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record TrackedEntitySnapshot(
    String trackingId,
    String serializerId,
    String entityId,
    UUID worldId,
    Instant capturedAt,
    JsonElement serializedState
) {

  public TrackedEntitySnapshot {
    if (trackingId == null || trackingId.isBlank()) {
      throw new SessionValidationException("Tracked entity id cannot be blank.");
    }

    if (serializerId == null || serializerId.isBlank()) {
      throw new SessionValidationException("Tracked entity serializer id cannot be blank.");
    }

    if (entityId != null && entityId.isBlank()) {
      throw new SessionValidationException("Tracked entity live id cannot be blank when provided.");
    }

    Objects.requireNonNull(worldId, "worldId");
    Objects.requireNonNull(capturedAt, "capturedAt");
    serializedState = StorageJsonUtil.deepCopy(serializedState);
  }
}
