package com.lynnaris.akos.minigame.visceral.state;

import java.util.UUID;
import org.joml.Vector3i;

public final class BodyState {

    private String bodyId;
    private Vector3i blockPosition;
    private boolean opened;
    private UUID searchedBy;
    private String lootItemId;
    private OrganType organType;
    private int poseNumber;

    private BodyState() {
    }

    public BodyState(
        String bodyId,
        Vector3i blockPosition,
        String lootItemId,
        OrganType organType,
        int poseNumber
    ) {
        this.bodyId = bodyId;
        this.blockPosition = blockPosition;
        this.lootItemId = lootItemId;
        this.organType = organType;
        this.poseNumber = poseNumber;
    }

    public String getBodyId() {
        return bodyId;
    }

    public Vector3i getBlockPosition() {
        return blockPosition;
    }

    public boolean isOpened() {
        return opened;
    }

    public UUID getSearchedBy() {
        return searchedBy;
    }

    public String getLootItemId() {
        return lootItemId;
    }

    public OrganType getOrganType() {
        return organType;
    }

    public int getPoseNumber() {
        return poseNumber;
    }

    public void markOpened(UUID searchedBy) {
        this.opened = true;
        this.searchedBy = searchedBy;
    }
}
