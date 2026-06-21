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
        GameBlockUtil.requireBlock(VisceralKeyAssets.CORPSE_BLOCK_ID);
        GameBlockUtil.requireBlock(VisceralKeyAssets.CORPSE_OPEN_BLOCK_ID);

        for (int poseNumber = 1; poseNumber <= 4; poseNumber++) {
            requireCorpseAnimationBlock(poseNumber);
        }
    }

    public static void placeClosedCorpse(World world, Vector3ic position, int poseNumber) {
        BlockType corpseBlock = requireCorpseAnimationBlock(poseNumber);
        GameBlockUtil.setBlock(world, position, corpseBlock, "Corpse animation " + VisceralKeyAssets.corpseAnimationId(poseNumber));
    }

    private static BlockType requireCorpseAnimationBlock(int poseNumber) {
        String animationId = VisceralKeyAssets.corpseAnimationId(poseNumber);
        BlockType animationBlock = GameBlockUtil.requireBlockState(
            VisceralKeyAssets.CORPSE_BLOCK_ID,
            animationId
        );

        if (!animationId.equals(animationBlock.getCustomModelAnimation())) {
            throw new SessionValidationException(
                "Corpse animation block for '" + animationId + "' must set customModelAnimation '" + animationId + "'."
            );
        }

        return animationBlock;
    }
}
