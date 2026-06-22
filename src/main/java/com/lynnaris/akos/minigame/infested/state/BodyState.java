package com.lynnaris.akos.minigame.infested.state;

import java.util.UUID;
import org.joml.Vector3i;

public final class BodyState {

    private String bodyId;
    private Vector3i blockPosition;
    private int poseNumber;
    private OrganType organType;
    private boolean opened;
    private UUID openedBy;
    private Long openedAtActiveSecond;

    private BodyState() {
    }

    public BodyState(String bodyId, Vector3i blockPosition, int poseNumber, OrganType organType) {
        this.bodyId = bodyId;
        this.blockPosition = new Vector3i(blockPosition);
        this.poseNumber = poseNumber;
        this.organType = organType;
    }

    public String getBodyId() {
        return bodyId;
    }

    public Vector3i getBlockPosition() {
        return blockPosition;
    }

    public int getPoseNumber() {
        return poseNumber;
    }

    public OrganType getOrganType() {
        return organType;
    }

    public boolean hasOrgan() {
        return organType != null;
    }

    public boolean isOpened() {
        return opened;
    }

    public UUID getOpenedBy() {
        return openedBy;
    }

    public Long getOpenedAtActiveSecond() {
        return openedAtActiveSecond;
    }

    public void markOpened(UUID playerId, long activeSecond) {
        if (opened) {
            return;
        }

        opened = true;
        openedBy = playerId;
        openedAtActiveSecond = activeSecond;
    }
}
