package com.lynnaris.akos.minigame.infested.state;

import java.util.UUID;
import org.joml.Vector3i;

public final class ThreatSpawnState {

    private String threatId;
    private String entityId;
    private Vector3i spawnPosition;
    private int zone;
    private boolean spawned;
    private UUID spawnedEntityUuid;

    private ThreatSpawnState() {
    }

    public ThreatSpawnState(String threatId, String entityId, Vector3i spawnPosition, int zone) {
        this.threatId = threatId;
        this.entityId = entityId;
        this.spawnPosition = new Vector3i(spawnPosition);
        this.zone = zone;
    }

    public String getThreatId() {
        return threatId;
    }

    public String getEntityId() {
        return entityId;
    }

    public Vector3i getSpawnPosition() {
        return spawnPosition;
    }

    public int getZone() {
        return zone;
    }

    public boolean isSpawned() {
        return spawned;
    }

    public UUID getSpawnedEntityUuid() {
        return spawnedEntityUuid;
    }

    public void markSpawned(UUID entityUuid) {
        spawned = true;
        spawnedEntityUuid = entityUuid;
    }

    public void clearSpawned() {
        spawned = false;
        spawnedEntityUuid = null;
    }
}
