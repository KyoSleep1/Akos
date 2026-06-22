package com.lynnaris.akos.minigame.infested.util;

import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.minigame.infested.config.InfestedAssets;
import org.joml.Vector3ic;

public final class InfestedBlockUtil {

    private InfestedBlockUtil() {
    }

    public static void validateSearchableBlocks() {
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.LOCKER_BLOCK_ID);
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.LOCKER_OPEN_BLOCK_ID);
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.CHEST_BLOCK_ID);
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.CHEST_OPEN_BLOCK_ID);
    }

    public static void validateCorpseBlocks() {
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.CORPSE_BLOCK_ID);
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.CORPSE_OPEN_BLOCK_ID);

        for (int poseNumber = 1; poseNumber <= 4; poseNumber++) {
            requireCorpsePoseStateVariant(InfestedAssets.CORPSE_BLOCK_ID, poseNumber);
            requireCorpsePoseStateVariant(InfestedAssets.CORPSE_OPEN_BLOCK_ID, poseNumber);
        }
    }

    public static void validateVisceralDoorStates() {
        GameBlockUtil.requirePlaceableBlockType(InfestedAssets.VISCERAL_DOOR_BLOCK_ID);

        for (int stage = 1; stage <= 4; stage++) {
            GameBlockUtil.requireBlockStateVariant(
                InfestedAssets.VISCERAL_DOOR_BLOCK_ID,
                InfestedAssets.visceralDoorStageState(stage)
            );
        }
    }

    public static void placeContainer(World world, Vector3ic position, String blockItemId) {
        GameBlockUtil.setPlacedBlockType(
            world,
            position,
            GameBlockUtil.requirePlaceableBlockType(blockItemId),
            "Container"
        );
    }

    public static void placeCorpsePoseStateVariant(World world, Vector3ic position, int poseNumber) {
        placeCorpsePoseStateVariant(world, position, InfestedAssets.CORPSE_BLOCK_ID, poseNumber, "Corpse");
    }

    public static void placeOpenCorpsePoseStateVariant(World world, Vector3ic position, int poseNumber) {
        placeCorpsePoseStateVariant(world, position, InfestedAssets.CORPSE_OPEN_BLOCK_ID, poseNumber, "Open corpse");
    }

    public static void placeVisceralDoorBase(World world, Vector3ic position) {
        GameBlockUtil.setPlacedBlockType(
            world,
            position,
            GameBlockUtil.requirePlaceableBlockType(InfestedAssets.VISCERAL_DOOR_BLOCK_ID),
            "Visceral Door"
        );
    }

    public static void placeVisceralDoorStage(World world, Vector3ic position, int stage) {
        GameBlockUtil.setPlacedBlockState(
            world,
            position,
            InfestedAssets.VISCERAL_DOOR_BLOCK_ID,
            InfestedAssets.visceralDoorStageState(stage),
            "Visceral Door stage"
        );
    }

    public static void placeShipDoorState(World world, Vector3ic position, String stateId) {
        GameBlockUtil.setPlacedBlockState(
            world,
            position,
            InfestedAssets.SHIP_DOOR_BLOCK_ID,
            stateId,
            "Ship door"
        );
    }

    public static void placeShipDoorBase(World world, Vector3ic position) {
        GameBlockUtil.setPlacedBlockType(
            world,
            position,
            GameBlockUtil.requirePlaceableBlockType(InfestedAssets.SHIP_DOOR_BLOCK_ID),
            "Ship door"
        );
    }

    private static void placeCorpsePoseStateVariant(
        World world,
        Vector3ic position,
        String blockItemId,
        int poseNumber,
        String label
    ) {
        String stateId = InfestedAssets.corpseAnimationId(poseNumber);
        requireCorpsePoseStateVariant(blockItemId, poseNumber);
        GameBlockUtil.setPlacedBlockState(
            world,
            position,
            blockItemId,
            stateId,
            label + " animation " + stateId
        );
    }

    private static BlockType requireCorpsePoseStateVariant(String blockItemId, int poseNumber) {
        String stateId = InfestedAssets.corpseAnimationId(poseNumber);
        BlockType stateVariant = GameBlockUtil.requireBlockStateVariant(blockItemId, stateId);
        String customModelAnimation = stateVariant.getCustomModelAnimation();

        if (customModelAnimation == null || customModelAnimation.isBlank()) {
            throw new SessionValidationException(
                "Corpse block '" + blockItemId + "' state '" + stateId + "' must set a customModelAnimation."
            );
        }

        return stateVariant;
    }
}
