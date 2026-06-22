package com.lynnaris.akos.minigame.infested.config;

import java.util.LinkedHashSet;
import java.util.Set;

public final class InfestedAssets {

    public static final String ACCESS_CARD_ITEM_ID = "Access_Card";
    public static final String BRAIN_ITEM_ID = "Brain";
    public static final String HEART_ITEM_ID = "Heart";
    public static final String LUNGS_ITEM_ID = "Lungs";
    public static final String STOMACH_ITEM_ID = "Stomach";

    public static final String LOCKER_BLOCK_ID = "Locker";
    public static final String LOCKER_OPEN_BLOCK_ID = "Locker_Open";
    public static final String CHEST_BLOCK_ID = "Chest";
    public static final String CHEST_OPEN_BLOCK_ID = "Chest_Open";

    public static final String CORPSE_BLOCK_ID = "Corpse";
    public static final String CORPSE_OPEN_BLOCK_ID = "Corpse_Open";
    public static final String CORPSE_ANIMATION_PREFIX = "Pose_";

    public static final String VISCERAL_DOOR_BLOCK_ID = "Visceral_Door";
    public static final String VISCERAL_DOOR_STAGE_PREFIX = "Visceral_Door_";

    public static final String SHIP_DOOR_BLOCK_ID = "Door";
    public static final String DOOR_OPEN_STATE = "OpenDoorOut";
    public static final String DOOR_BLOCKED_STATE = "Blocked";

    public static final String LIVING_CORPSE_NORMAL_ID = "Living_Corpse_Normal";
    public static final String LIVING_CORPSE_FAST_ID = "Living_Corpse_Fast";
    public static final String LIVING_CORPSE_SLOW_ID = "Living_Corpse_Slow";

    private InfestedAssets() {
    }

    public static Set<String> gameItemIds() {
        return new LinkedHashSet<>(Set.of(
            ACCESS_CARD_ITEM_ID,
            BRAIN_ITEM_ID,
            HEART_ITEM_ID,
            LUNGS_ITEM_ID,
            STOMACH_ITEM_ID
        ));
    }

    public static boolean isGameItem(String itemId) {
        return itemId != null && gameItemIds().contains(itemId);
    }

    public static String corpseAnimationId(int poseNumber) {
        return CORPSE_ANIMATION_PREFIX + poseNumber;
    }

    public static String visceralDoorStageState(int stage) {
        return VISCERAL_DOOR_STAGE_PREFIX + stage;
    }
}
