package com.lynnaris.akos.minigame.visceral.config;

import java.util.LinkedHashSet;
import java.util.Set;

public final class VisceralKeyAssets {

    public static final String KNIFE_ITEM_ID = "Knife";
    public static final String BRAIN_ITEM_ID = "Brain";
    public static final String HEART_ITEM_ID = "Heart";
    public static final String LUNGS_ITEM_ID = "Lungs";
    public static final String STOMACH_ITEM_ID = "Stomach";
    public static final String FLESH_ITEM_ID = "Flesh";
    public static final String CORPSE_BLOCK_ID = "Corpse";
    public static final String CORPSE_OPEN_BLOCK_ID = "Corpse_Open";
    public static final String CORPSE_ANIMATION_PREFIX = "Pose_";
    public static final String DOOR_BLOCK_ID = "Visceral_Door";
    public static final String DOOR_OPEN_STATE = "OpenDoorOut";

    private VisceralKeyAssets() {
    }

    public static Set<String> gameItemIds() {
        return new LinkedHashSet<>(Set.of(
            KNIFE_ITEM_ID,
            BRAIN_ITEM_ID,
            HEART_ITEM_ID,
            LUNGS_ITEM_ID,
            STOMACH_ITEM_ID,
            FLESH_ITEM_ID
        ));
    }

    public static boolean isGameItem(String itemId) {
        return itemId != null && gameItemIds().contains(itemId);
    }

    public static String corpseAnimationId(int poseNumber) {
        return CORPSE_ANIMATION_PREFIX + poseNumber;
    }
}
