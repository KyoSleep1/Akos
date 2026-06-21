package com.lynnaris.akos.minigame.visceral.util;

import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import org.joml.Vector3ic;

public final class VisceralKeyBlockUtil {

    private VisceralKeyBlockUtil() {
    }

    public static void validateCorpseBlocks() {
        GameBlockUtil.requirePlaceableBlockType(VisceralKeyAssets.CORPSE_BLOCK_ID);
        GameBlockUtil.requirePlaceableBlockType(VisceralKeyAssets.CORPSE_OPEN_BLOCK_ID);

        for (int poseNumber = 1; poseNumber <= 4; poseNumber++) {
            requireCorpsePoseStateVariant(VisceralKeyAssets.CORPSE_BLOCK_ID, poseNumber);
            requireCorpsePoseStateVariant(VisceralKeyAssets.CORPSE_OPEN_BLOCK_ID, poseNumber);
        }
    }

    public static void placeCorpsePoseStateVariant(World world, Vector3ic position, int poseNumber) {
        placeCorpsePoseStateVariant(world, position, VisceralKeyAssets.CORPSE_BLOCK_ID, poseNumber, "Corpse");
    }

    public static void placeOpenCorpsePoseStateVariant(World world, Vector3ic position, int poseNumber) {
        placeCorpsePoseStateVariant(world, position, VisceralKeyAssets.CORPSE_OPEN_BLOCK_ID, poseNumber, "Open corpse");
    }

    private static void placeCorpsePoseStateVariant(
        World world,
        Vector3ic position,
        String blockItemId,
        int poseNumber,
        String label
    ) {
        String stateId = VisceralKeyAssets.corpseAnimationId(poseNumber);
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
        String stateId = VisceralKeyAssets.corpseAnimationId(poseNumber);
        BlockType stateVariant = GameBlockUtil.requireBlockStateVariant(
            blockItemId,
            stateId
        );

        String customModelAnimation = stateVariant.getCustomModelAnimation();

        if (customModelAnimation == null || customModelAnimation.isBlank()) {
            throw new SessionValidationException(
                "Corpse block '" + blockItemId + "' state '" + stateId + "' must set a customModelAnimation."
            );
        }

        return stateVariant;
    }
}
