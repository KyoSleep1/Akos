package com.lynnaris.akos.game.util.block;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.exception.SessionValidationException;
import java.util.logging.Level;
import org.joml.Vector3ic;

public final class GameBlockUtil {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private GameBlockUtil() {
    }

    public static BlockType requireBlock(String blockId) {
        BlockType blockType = BlockType.getAssetMap().getAsset(blockId);

        if (blockType == null || blockType.isUnknown()) {
            throw new SessionValidationException("Block '" + blockId + "' is required.");
        }

        return blockType;
    }

    public static BlockType requireBlockState(String blockId, String state) {
        BlockType blockType = requireBlock(blockId);
        BlockType stateBlock = blockType.getBlockForState(state);

        if (stateBlock == null || stateBlock.isUnknown()) {
            throw new SessionValidationException(
                "Block '" + blockId + "' must expose state '" + state + "'."
            );
        }

        return stateBlock;
    }

    public static void setBlock(World world, Vector3ic position, BlockType blockType, String label) {
        WorldChunk chunk = world.getChunkIfLoaded(ChunkUtil.indexChunkFromBlock(position.x(), position.z()));

        if (chunk == null) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " " + label + " chunk is not loaded at " + position + ".");
            return;
        }

        chunk.setBlock(position.x(), position.y(), position.z(), blockType);
        chunk.markNeedsSaving();
    }

    public static boolean matches(Vector3ic position, Vector3ic target) {
        return position != null
            && target != null
            && position.x() == target.x()
            && position.y() == target.y()
            && position.z() == target.z();
    }
}
