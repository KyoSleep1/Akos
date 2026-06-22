package com.lynnaris.akos.minigame.infested.state;

import java.util.UUID;
import org.joml.Vector3i;

public final class SearchableContainerState {

    private String containerId;
    private SearchableContainerType containerType;
    private Vector3i blockPosition;
    private boolean containsAccessCard;
    private boolean opened;
    private UUID openedBy;
    private Long openedAtActiveSecond;

    private SearchableContainerState() {
    }

    public SearchableContainerState(
        String containerId,
        SearchableContainerType containerType,
        Vector3i blockPosition,
        boolean containsAccessCard
    ) {
        this.containerId = containerId;
        this.containerType = containerType;
        this.blockPosition = new Vector3i(blockPosition);
        this.containsAccessCard = containsAccessCard;
    }

    public String getContainerId() {
        return containerId;
    }

    public SearchableContainerType getContainerType() {
        return containerType;
    }

    public Vector3i getBlockPosition() {
        return blockPosition;
    }

    public boolean containsAccessCard() {
        return containsAccessCard;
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
