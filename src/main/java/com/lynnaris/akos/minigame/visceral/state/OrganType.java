package com.lynnaris.akos.minigame.visceral.state;

import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum OrganType {
    BRAIN(VisceralKeyAssets.BRAIN_ITEM_ID),
    HEART(VisceralKeyAssets.HEART_ITEM_ID),
    LUNGS(VisceralKeyAssets.LUNGS_ITEM_ID),
    STOMACH(VisceralKeyAssets.STOMACH_ITEM_ID);

    private static final List<OrganType> REQUIRED_ORGANS = List.of(values());

    private final String itemId;

    OrganType(String itemId) {
        this.itemId = itemId;
    }

    public String itemId() {
        return itemId;
    }

    public static List<OrganType> requiredOrgans() {
        return REQUIRED_ORGANS;
    }

    public static Optional<OrganType> fromItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return Optional.empty();
        }

        String normalizedItemId = itemId.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
            .filter(organ -> organ.itemId.toLowerCase(Locale.ROOT).equals(normalizedItemId))
            .findFirst();
    }

    public static boolean isOrganItem(String itemId) {
        return fromItemId(itemId).isPresent();
    }
}
