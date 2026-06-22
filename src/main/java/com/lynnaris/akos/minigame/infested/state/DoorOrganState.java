package com.lynnaris.akos.minigame.infested.state;

import java.util.UUID;

public final class DoorOrganState {

    private OrganType organType;
    private boolean filled;
    private UUID placedBy;
    private Long placedAtActiveSecond;

    private DoorOrganState() {
    }

    public DoorOrganState(OrganType organType) {
        this.organType = organType;
    }

    public OrganType getOrganType() {
        return organType;
    }

    public boolean isFilled() {
        return filled;
    }

    public UUID getPlacedBy() {
        return placedBy;
    }

    public Long getPlacedAtActiveSecond() {
        return placedAtActiveSecond;
    }

    public void fill(UUID playerId, long activeSecond) {
        if (filled) {
            return;
        }

        filled = true;
        placedBy = playerId;
        placedAtActiveSecond = activeSecond;
    }
}
