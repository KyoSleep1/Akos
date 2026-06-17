package com.lynnaris.akos.game.world;

import com.google.gson.JsonElement;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.snapshot.WorldRestoreTargetSnapshot;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class WorldRestoreTarget {

    private final String targetId;
    private final String contractId;
    private final UUID worldId;
    private final Instant capturedAt;
    private final JsonElement serializedState;

    public WorldRestoreTarget(
        String targetId,
        String contractId,
        UUID worldId,
        Instant capturedAt,
        JsonElement serializedState
    ) {
        if (targetId == null || targetId.isBlank()) {
            throw new SessionValidationException("World restore target id cannot be blank.");
        }

        if (contractId == null || contractId.isBlank()) {
            throw new SessionValidationException("World restore contract id cannot be blank.");
        }

        this.targetId = targetId;
        this.contractId = contractId;
        this.worldId = Objects.requireNonNull(worldId, "worldId");
        this.capturedAt = Objects.requireNonNull(capturedAt, "capturedAt");
        this.serializedState = StorageJsonUtil.deepCopy(serializedState);
    }

    public static WorldRestoreTarget restore(WorldRestoreTargetSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new WorldRestoreTarget(
            snapshot.targetId(),
            snapshot.contractId(),
            snapshot.worldId(),
            snapshot.capturedAt(),
            snapshot.serializedState()
        );
    }

    public String getTargetId() {
        return targetId;
    }

    public String getContractId() {
        return contractId;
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

    public WorldRestoreTargetSnapshot snapshot() {
        return new WorldRestoreTargetSnapshot(
            targetId,
            contractId,
            worldId,
            capturedAt,
            serializedState
        );
    }
}
