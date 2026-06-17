package com.lynnaris.akos.game.world;

import com.google.gson.JsonElement;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.snapshot.TrackedEntitySnapshot;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class TrackedEntityState {

    private final String trackingId;
    private final String serializerId;
    private final String entityId;
    private final UUID worldId;
    private final Instant capturedAt;
    private final JsonElement serializedState;

    public TrackedEntityState(
        String trackingId,
        String serializerId,
        String entityId,
        UUID worldId,
        Instant capturedAt,
        JsonElement serializedState
    ) {
        if (trackingId == null || trackingId.isBlank()) {
            throw new SessionValidationException("Tracked entity id cannot be blank.");
        }

        if (serializerId == null || serializerId.isBlank()) {
            throw new SessionValidationException("Tracked entity serializer id cannot be blank.");
        }

        if (entityId != null && entityId.isBlank()) {
            throw new SessionValidationException("Tracked entity live id cannot be blank when provided.");
        }

        this.trackingId = trackingId;
        this.serializerId = serializerId;
        this.entityId = entityId;
        this.worldId = Objects.requireNonNull(worldId, "worldId");
        this.capturedAt = Objects.requireNonNull(capturedAt, "capturedAt");
        this.serializedState = StorageJsonUtil.deepCopy(serializedState);
    }

    public static TrackedEntityState restore(TrackedEntitySnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new TrackedEntityState(
            snapshot.trackingId(),
            snapshot.serializerId(),
            snapshot.entityId(),
            snapshot.worldId(),
            snapshot.capturedAt(),
            snapshot.serializedState()
        );
    }

    public String getTrackingId() {
        return trackingId;
    }

    public String getSerializerId() {
        return serializerId;
    }

    public String getEntityId() {
        return entityId;
    }

    public UUID getWorldId() {
        return worldId;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    public JsonElement getSerializedState() {
        return StorageJsonUtil.deepCopy(serializedState);
    }

    public <T> T deserializeState(Class<T> stateType) {
        return StorageJsonUtil.fromJsonElement(serializedState, stateType);
    }

    public TrackedEntitySnapshot snapshot() {
        return new TrackedEntitySnapshot(
            trackingId,
            serializerId,
            entityId,
            worldId,
            capturedAt,
            serializedState
        );
    }
}
