package com.lynnaris.akos.minigame.visceral.state;

import java.util.UUID;

public final class DoorOrganState {

    private OrganType organType;
    private boolean filled;
    private UUID filledBy;
    private Long filledAtActiveSecond;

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

    public UUID getFilledBy() {
        return filledBy;
    }

    public Long getFilledAtActiveSecond() {
        return filledAtActiveSecond;
    }

    public void fill(UUID filledBy, long filledAtActiveSecond) {
        this.filled = true;
        this.filledBy = filledBy;
        this.filledAtActiveSecond = filledAtActiveSecond;
    }
}
