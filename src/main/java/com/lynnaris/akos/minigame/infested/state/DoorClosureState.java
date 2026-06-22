package com.lynnaris.akos.minigame.infested.state;

import org.joml.Vector3i;

public final class DoorClosureState {

    private String closureId;
    private Vector3i blockPosition;
    private boolean blocked;

    private DoorClosureState() {
    }

    public DoorClosureState(String closureId, Vector3i blockPosition) {
        this.closureId = closureId;
        this.blockPosition = new Vector3i(blockPosition);
    }

    public String getClosureId() {
        return closureId;
    }

    public Vector3i getBlockPosition() {
        return blockPosition;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void markBlocked() {
        blocked = true;
    }

    public void clearBlocked() {
        blocked = false;
    }
}
