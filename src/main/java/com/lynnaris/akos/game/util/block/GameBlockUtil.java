package com.lynnaris.akos.game.util.block;

import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.universe.world.World;
import org.joml.Vector3i;
import com.lynnaris.akos.game.exception.SessionValidationException;
import org.joml.Vector3ic;

public final class GameBlockUtil {

    private GameBlockUtil() {
    }

    public static BlockType requirePlaceableBlockType(String blockItemId) {
        Item blockItem = requireBlockItem(blockItemId);
        String resolvedBlockId = blockItem.getBlockId();
        return requireBlockTypeById(resolvedBlockId, blockItemId);
    }

    public static Item requireBlockItem(String blockItemId) {
        Item blockItem = Item.getAssetMap().getAsset(blockItemId);

        if (blockItem == null) {
            throw new SessionValidationException("Block item '" + blockItemId + "' is required.");
        }

        if (!blockItem.hasBlockType() || blockItem.getBlockId() == null || blockItem.getBlockId().isBlank()) {
            throw new SessionValidationException("Item '" + blockItemId + "' must expose a block type.");
        }

        return blockItem;
    }

    public static BlockType requireBlockStateVariant(String blockItemId, String stateId) {
        BlockType blockType = requirePlaceableBlockType(blockItemId);
        return requireBlockStateVariant(blockType, blockItemId, stateId);
    }

    public static BlockType requireBlockStateVariant(BlockType blockType, String labelId, String stateId) {
        return requireBlockStateVariantInternal(blockType, labelId, stateId);
    }

    public static BlockType requirePlacedBlockType(World world, Vector3ic position, String label) {
        BlockType blockType = world.getBlockType(new Vector3i(position));

        if (blockType == null || blockType.isUnknown()) {
            throw new SessionValidationException(label + " is required at " + position + ".");
        }

        return blockType;
    }

    public static BlockType requireBlockTypeById(String blockId) {
        return requireBlockTypeById(blockId, blockId);
    }

    public static BlockType requireBlockStateVariantByBlockId(String blockId, String stateId) {
        BlockType blockType = requireBlockTypeById(blockId);
        return requireBlockStateVariant(blockType, blockId, stateId);
    }

    public static void setPlacedBlockStateByBlockId(
        World world,
        Vector3ic position,
        String blockId,
        String stateId,
        String label
    ) {
        BlockType baseBlockType = requireBlockTypeById(blockId);
        requireBlockStateVariant(baseBlockType, blockId, stateId);
        world.setBlock(position.x(), position.y(), position.z(), baseBlockType.getId());
        world.setBlockInteractionState(new Vector3i(position), baseBlockType, stateId);
    }

    public static void setPlacedBlockStateFromWorld(
        World world,
        Vector3ic position,
        String stateId,
        String label
    ) {
        BlockType placedBlockType = requirePlacedBlockType(world, position, label);
        requireBlockStateVariant(placedBlockType, label, stateId);
        world.setBlockInteractionState(new Vector3i(position), placedBlockType, stateId);
    }

    private static BlockType requireBlockTypeById(String blockId, String labelId) {
        BlockType blockType = blockId == null ? null : BlockType.getAssetMap().getAsset(blockId);

        if (blockType == null || blockType.isUnknown()) {
            throw new SessionValidationException("Block '" + labelId + "' is required.");
        }

        return blockType;
    }

    private static BlockType requireBlockStateVariantInternal(BlockType blockType, String labelId, String stateId) {
        BlockType stateVariant = blockType.getBlockForState(stateId);

        if (stateVariant == null || stateVariant.isUnknown()) {
            throw new SessionValidationException(
                "Block '" + labelId + "' must expose state '" + stateId + "'."
            );
        }

        return stateVariant;
    }

    public static void setPlacedBlockType(World world, Vector3ic position, BlockType blockType, String label) {
        world.setBlock(position.x(), position.y(), position.z(), blockType.getId());
    }

    public static void setPlacedBlockState(
        World world,
        Vector3ic position,
        String blockItemId,
        String stateId,
        String label
    ) {
        BlockType baseBlockType = requirePlaceableBlockType(blockItemId);
        requireBlockStateVariantInternal(baseBlockType, blockItemId, stateId);
        world.setBlock(position.x(), position.y(), position.z(), baseBlockType.getId());
        world.setBlockInteractionState(new Vector3i(position), baseBlockType, stateId);
    }

    public static boolean matches(Vector3ic position, Vector3ic target) {
        return position != null
            && target != null
            && position.x() == target.x()
            && position.y() == target.y()
            && position.z() == target.z();
    }
}
