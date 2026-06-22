package com.lynnaris.akos.minigame.infested.state;

import com.lynnaris.akos.minigame.infested.config.InfestedAssets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum OrganType {
    BRAIN(InfestedAssets.BRAIN_ITEM_ID),
    HEART(InfestedAssets.HEART_ITEM_ID),
    LUNGS(InfestedAssets.LUNGS_ITEM_ID),
    STOMACH(InfestedAssets.STOMACH_ITEM_ID);

    private final String itemId;

    OrganType(String itemId) {
        this.itemId = itemId;
    }

    public String itemId() {
        return itemId;
    }

    public static List<OrganType> requiredOrgans() {
        return List.of(values());
    }

    public static Optional<OrganType> fromItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return Optional.empty();
        }

        return Arrays.stream(values())
            .filter(organType -> organType.itemId.equals(itemId))
            .findFirst();
    }
}
