package com.lynnaris.akos.minigame.infested.state;

import java.util.UUID;

public final class OrganPlacementState {

    private OrganType organType;
    private boolean placed;
    private UUID placedBy;
    private Long placedAtActiveSecond;

    private OrganPlacementState() {
    }

    public OrganPlacementState(OrganType organType) {
        this.organType = organType;
    }

    public OrganType getOrganType() {
        return organType;
    }

    public boolean isPlaced() {
        return placed;
    }

    public UUID getPlacedBy() {
        return placedBy;
    }

    public Long getPlacedAtActiveSecond() {
        return placedAtActiveSecond;
    }

    public void place(UUID playerId, long activeSecond) {
        if (placed) {
            return;
        }

        placed = true;
        placedBy = playerId;
        placedAtActiveSecond = activeSecond;
    }
}
