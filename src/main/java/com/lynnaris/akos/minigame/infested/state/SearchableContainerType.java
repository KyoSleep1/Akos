package com.lynnaris.akos.minigame.infested.state;

import com.lynnaris.akos.minigame.infested.config.InfestedAssets;

public enum SearchableContainerType {
    LOCKER(InfestedAssets.LOCKER_BLOCK_ID, InfestedAssets.LOCKER_OPEN_BLOCK_ID),
    CHEST(InfestedAssets.CHEST_BLOCK_ID, InfestedAssets.CHEST_OPEN_BLOCK_ID);

    private final String closedBlockId;
    private final String openBlockId;

    SearchableContainerType(String closedBlockId, String openBlockId) {
        this.closedBlockId = closedBlockId;
        this.openBlockId = openBlockId;
    }

    public String closedBlockId() {
        return closedBlockId;
    }

    public String openBlockId() {
        return openBlockId;
    }
}
