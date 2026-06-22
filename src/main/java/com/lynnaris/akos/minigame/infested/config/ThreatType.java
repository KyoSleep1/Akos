package com.lynnaris.akos.minigame.infested.config;

public enum ThreatType {
    NORMAL(InfestedAssets.LIVING_CORPSE_NORMAL_ID),
    FAST(InfestedAssets.LIVING_CORPSE_FAST_ID),
    SLOW(InfestedAssets.LIVING_CORPSE_SLOW_ID);

    private final String entityId;

    ThreatType(String entityId) {
        this.entityId = entityId;
    }

    public String entityId() {
        return entityId;
    }
}
