package com.lynnaris.akos.minigame.visceral;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin;
import com.hypixel.hytale.builtin.teleport.Warp;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.Rotation;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.prefab.PrefabStore;
import com.hypixel.hytale.server.core.prefab.selection.buffer.PrefabBufferUtil;
import com.hypixel.hytale.server.core.prefab.selection.buffer.impl.IPrefabBuffer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;
import com.hypixel.hytale.server.core.util.PrefabUtil;
import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.listener.visceral.AkosPlayerDeathSystem;
import com.lynnaris.akos.listener.visceral.VisceralKeyBlockGuardSystems;
import com.lynnaris.akos.listener.visceral.VisceralKeyItemGuardSystems;
import com.lynnaris.akos.listener.visceral.VisceralKeyUseBlockSystem;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public final class VisceralKeyRuntimeUtil {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private VisceralKeyRuntimeUtil() {
    }

    public static void registerSystems(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyUseBlockSystem());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyBlockGuardSystems.BreakBlockGuard());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyBlockGuardSystems.DamageBlockGuard());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyBlockGuardSystems.PlaceBlockGuard());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyItemGuardSystems.DropRequiredOrganGuard());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyItemGuardSystems.PickupGuard());
        plugin.getEntityStoreRegistry().registerSystem(new AkosPlayerDeathSystem());
    }

    public static List<PlayerSessionState> collectAdventurePlayers() {
        List<PlayerSessionState> players = new ArrayList<>();

        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            Player player = safePlayer(playerRef);

            if (player == null || player.getGameMode() != GameMode.Adventure) {
                continue;
            }

            players.add(PlayerSessionState.registered(playerRef.getUuid(), playerRef.getUsername()));
        }

        return players;
    }

    public static void validateStartReadiness(VisceralKeyConfig config) {
        VisceralKeyArenaConfig arenaConfig = config.arenaConfig();

        validateWarp(arenaConfig.spawnWarpName());
        validatePrefab(arenaConfig.corpsePrefabId());
        validateItems(VisceralKeyAssets.gameItemIds());
        validateDoorBlock(arenaConfig.doorBlockId(), arenaConfig.doorOpenState());
    }

    public static void startSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        Warp spawnWarp = requireWarp(config.arenaConfig().spawnWarpName());
        World spawnWorld = requireWorld(spawnWarp.getWorld());
        state.setWorldId(spawnWorld.getWorldConfig().getUuid());
        state.save(session);

        pasteCorpses(spawnWorld, state, session.getSessionId());

        forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            cleanupGameItems(playerRef, store, playerRefComponent);
            giveItem(playerRef, store, playerRefComponent, VisceralKeyAssets.KNIFE_ITEM_ID, 1);
            teleportToWarp(playerRef, store, playerRefComponent, spawnWarp);
            showTitle(playerRef, "Visceral Key", "Find the organs and open the flesh door.");
        });
    }

    public static void restoreSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        World world = findStateWorld(state).orElseGet(() -> requireWorld(requireWarp(config.arenaConfig().spawnWarpName()).getWorld()));

        pasteUnopenedCorpses(world, state, session.getSessionId());

        if (state.isDoorOpened()) {
            openDoor(world, config.arenaConfig());
        }
    }

    public static void stopSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        findStateWorld(state).ifPresent(world -> {
            removeCorpses(world, state, session.getSessionId());
            closeDoor(world, config.arenaConfig());
        });

        forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> cleanupGameItems(playerRef, store, playerRefComponent));
    }

    public static void returnPlayersToSpawn(GameSession session) {
        forRegisteredPlayer(session, VisceralKeyRuntimeUtil::teleportToWorldSpawn);
    }

    public static void teleportReconnectedPlayer(PlayerSessionState playerState, VisceralKeyConfig config) {
        Warp spawnWarp = requireWarp(config.arenaConfig().spawnWarpName());
        PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

        if (playerRef == null) {
            return;
        }

        forPlayer(playerRef, (resolvedRef, store, playerRefComponent) -> teleportToWarp(
            resolvedRef,
            store,
            playerRefComponent,
            spawnWarp
        ));
    }

    public static boolean giveLoot(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        return giveItem(playerRef, store, playerRefComponent, itemId, 1);
    }

    public static boolean removeOneHeldItem(InteractionContext context, String itemId) {
        ItemContainer heldItemContainer = context.getHeldItemContainer();

        if (heldItemContainer == null) {
            return false;
        }

        short heldItemSlot = context.getHeldItemSlot();
        ItemStack heldItem = heldItemContainer.getItemStack(heldItemSlot);

        if (!isItem(heldItem, itemId)) {
            return false;
        }

        ItemStackSlotTransaction transaction = heldItemContainer.removeItemStackFromSlot(
            heldItemSlot,
            new ItemStack(itemId, 1),
            1
        );

        if (transaction.succeeded()) {
            context.setHeldItem(heldItemContainer.getItemStack(heldItemSlot));
        }

        return transaction.succeeded();
    }

    public static void removeCorpse(World world, BodyState bodyState, UUID sessionId) {
        Path prefabPath = PrefabStore.get().findAssetPrefabPath(bodyState.getPrefabId());

        if (prefabPath == null) {
            return;
        }

        IPrefabBuffer prefabBuffer = PrefabBufferUtil.getCached(prefabPath);
        Rotation rotation = rotationFor(bodyState);
        PrefabUtil.remove(
            prefabBuffer,
            world,
            bodyState.getBlockPosition().toVector3i(),
            rotation,
            true,
            randomFor(sessionId, bodyState.getBodyId()),
            0,
            1.0D
        );
    }

    public static void openDoor(GameSession session, VisceralKeyState state, VisceralKeyArenaConfig arenaConfig) {
        findStateWorld(state).ifPresent(world -> openDoor(world, arenaConfig));
    }

    public static void killAliveRegisteredPlayers(GameSession session) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            if (!playerState.isAlive()) {
                continue;
            }

            session.markPlayerDead(playerState.getPlayerId());
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef == null) {
                continue;
            }

            forPlayer(playerRef, (resolvedRef, store, playerRefComponent) -> DamageSystems.executeDamage(
                playerRefComponent,
                store,
                new Damage(Damage.NULL_SOURCE, DamageCause.ENVIRONMENT, Float.MAX_VALUE)
            ));
        }
    }

    public static void sendToRegisteredPlayers(GameSession session, String message) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef != null) {
                playerRef.sendMessage(Message.raw(message));
            }
        }
    }

    public static void warnRegisteredPlayers(GameSession session, int remainingSeconds) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef == null) {
                continue;
            }

            showTitle(playerRef, "Monster closing in", remainingSeconds + " seconds remain.");
        }
    }

    public static boolean isAllowedCompletionTrigger(String triggerId, VisceralKeyConfig config) {
        if (triggerId == null || triggerId.isBlank()) {
            return false;
        }

        if (triggerId.startsWith("debug:")) {
            return true;
        }

        Set<String> configuredTriggers = config.arenaConfig().completionTriggerIds();
        return configuredTriggers.isEmpty() || configuredTriggers.contains(triggerId);
    }

    public static boolean isItem(ItemStack itemStack, String itemId) {
        return itemStack != null
            && !itemStack.isEmpty()
            && itemId.equals(itemStack.getItemId());
    }

    public static boolean isVisceralKeyItem(ItemStack itemStack) {
        return itemStack != null
            && !itemStack.isEmpty()
            && VisceralKeyAssets.isGameItem(itemStack.getItemId());
    }

    private static void pasteCorpses(World world, VisceralKeyState state, UUID sessionId) {
        world.execute(() -> {
            for (BodyState bodyState : state.getBodies()) {
                pasteCorpse(world, bodyState, sessionId);
            }
        });
    }

    private static void pasteUnopenedCorpses(World world, VisceralKeyState state, UUID sessionId) {
        world.execute(() -> {
            for (BodyState bodyState : state.getBodies()) {
                if (!bodyState.isOpened()) {
                    pasteCorpse(world, bodyState, sessionId);
                }
            }
        });
    }

    private static void pasteCorpse(World world, BodyState bodyState, UUID sessionId) {
        Path prefabPath = PrefabStore.get().findAssetPrefabPath(bodyState.getPrefabId());

        if (prefabPath == null) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Missing corpse prefab '" + bodyState.getPrefabId() + "'.");
            return;
        }

        IPrefabBuffer prefabBuffer = PrefabBufferUtil.getCached(prefabPath);
        PrefabUtil.paste(
            prefabBuffer,
            world,
            bodyState.getBlockPosition().toVector3i(),
            rotationFor(bodyState),
            true,
            randomFor(sessionId, bodyState.getBodyId()),
            world.getEntityStore().getStore()
        );
    }

    private static void removeCorpses(World world, VisceralKeyState state, UUID sessionId) {
        world.execute(() -> {
            for (BodyState bodyState : state.getBodies()) {
                removeCorpse(world, bodyState, sessionId);
            }
        });
    }

    private static void openDoor(World world, VisceralKeyArenaConfig arenaConfig) {
        world.execute(() -> setDoorBlock(
            world,
            arenaConfig.doorPosition(),
            requireDoorOpenBlock(arenaConfig.doorBlockId(), arenaConfig.doorOpenState())
        ));
    }

    private static void closeDoor(World world, VisceralKeyArenaConfig arenaConfig) {
        world.execute(() -> setDoorBlock(
            world,
            arenaConfig.doorPosition(),
            requireBlock(arenaConfig.doorBlockId())
        ));
    }

    private static void setDoorBlock(World world, BlockPosition position, BlockType blockType) {
        WorldChunk chunk = world.getChunkIfLoaded(ChunkUtil.indexChunkFromBlock(position.x(), position.z()));

        if (chunk == null) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Door chunk is not loaded at " + position + ".");
            return;
        }

        chunk.setBlock(position.x(), position.y(), position.z(), blockType);
        chunk.markNeedsSaving();
    }

    private static void validateWarp(String warpName) {
        requireWarp(warpName);
    }

    private static Warp requireWarp(String warpName) {
        TeleportPlugin teleportPlugin = TeleportPlugin.get();

        if (!teleportPlugin.isWarpsLoaded()) {
            teleportPlugin.loadWarps();
        }

        Warp warp = teleportPlugin.getWarps().get(warpName.toLowerCase(Locale.ROOT));

        if (warp == null) {
            throw new SessionValidationException("Warp '" + warpName + "' is required for Visceral Key.");
        }

        return warp;
    }

    private static void validatePrefab(String prefabId) {
        if (PrefabStore.get().findAssetPrefabPath(prefabId) == null) {
            throw new SessionValidationException("Prefab '" + prefabId + "' is required for Visceral Key.");
        }
    }

    private static void validateItems(Set<String> itemIds) {
        for (String itemId : itemIds) {
            if (Item.getAssetMap().getAsset(itemId) == null) {
                throw new SessionValidationException("Item '" + itemId + "' is required for Visceral Key.");
            }
        }
    }

    private static void validateDoorBlock(String doorBlockId, String openState) {
        requireDoorOpenBlock(doorBlockId, openState);
    }

    private static BlockType requireDoorOpenBlock(String doorBlockId, String openState) {
        BlockType doorBlock = requireBlock(doorBlockId);
        BlockType openDoorBlock = doorBlock.getBlockForState(openState);

        if (openDoorBlock == null || openDoorBlock.isUnknown()) {
            throw new SessionValidationException(
                "Door block '" + doorBlockId + "' must expose state '" + openState + "'."
            );
        }

        return openDoorBlock;
    }

    private static BlockType requireBlock(String blockId) {
        BlockType blockType = BlockType.getAssetMap().getAsset(blockId);

        if (blockType == null || blockType.isUnknown()) {
            throw new SessionValidationException("Block '" + blockId + "' is required for Visceral Key.");
        }

        return blockType;
    }

    private static World requireWorld(String worldName) {
        World world = Universe.get().getWorld(worldName);

        if (world == null) {
            throw new SessionValidationException("World '" + worldName + "' is required for Visceral Key.");
        }

        return world;
    }

    private static java.util.Optional<World> findStateWorld(VisceralKeyState state) {
        if (state.getWorldId() == null) {
            return java.util.Optional.empty();
        }

        return java.util.Optional.ofNullable(Universe.get().getWorld(state.getWorldId()));
    }

    private static void forRegisteredPlayer(GameSession session, PlayerWorldAction action) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef != null) {
                forPlayer(playerRef, action);
            }
        }
    }

    private static void forPlayer(PlayerRef playerRef, PlayerWorldAction action) {
        World world = Universe.get().getWorld(playerRef.getWorldUuid());

        if (world == null) {
            return;
        }

        world.execute(() -> {
            Ref<EntityStore> playerRefComponent = playerRef.getReference();

            if (playerRefComponent == null || !playerRefComponent.isValid()) {
                return;
            }

            action.accept(playerRef, playerRefComponent.getStore(), playerRefComponent);
        });
    }

    private static void cleanupGameItems(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        Player player = store.getComponent(playerRefComponent, Player.getComponentType());

        if (player == null) {
            return;
        }

        Inventory inventory = player.getInventory();
        cleanContainer(inventory.getHotbar());
        cleanContainer(inventory.getTools());
        cleanContainer(inventory.getUtility());
        cleanContainer(inventory.getStorage());
        cleanContainer(inventory.getBackpack());
    }

    private static void cleanContainer(ItemContainer container) {
        if (container == null) {
            return;
        }

        container.replaceAll((slot, itemStack) -> isVisceralKeyItem(itemStack) ? ItemStack.EMPTY : itemStack);
    }

    private static boolean giveItem(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId,
        int quantity
    ) {
        ItemStackTransaction transaction = Player.giveItem(new ItemStack(itemId, quantity), playerRefComponent, store);

        if (!transaction.succeeded()) {
            playerRef.sendMessage(Message.raw("AKOS: Could not give " + itemId + ". Check inventory space."));
        }

        return transaction.succeeded();
    }

    private static void teleportToWarp(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        Warp warp
    ) {
        store.putComponent(playerRefComponent, Teleport.getComponentType(), warp.toTeleport());
        playerRef.sendMessage(Message.raw("AKOS: warped to " + warp.getId() + "."));
    }

    private static void teleportToWorldSpawn(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        World world = store.getExternalData().getWorld();
        Transform spawn = world.getWorldConfig().getSpawnProvider().getSpawnPoint(world, playerRef.getUuid());
        store.putComponent(playerRefComponent, Teleport.getComponentType(), Teleport.createForPlayer(world, spawn));
    }

    private static Player safePlayer(PlayerRef playerRef) {
        try {
            return playerRef.getComponent(Player.getComponentType());
        } catch (RuntimeException exception) {
            LOGGER.at(Level.FINE).log(Reference.LOG_PREFIX + " Could not read player component.", exception);
            return null;
        }
    }

    private static Rotation rotationFor(BodyState bodyState) {
        return Rotation.ofDegrees(bodyState.getRotationQuarterTurns() * 90);
    }

    private static Random randomFor(UUID sessionId, String salt) {
        return new Random(sessionId.getMostSignificantBits() ^ sessionId.getLeastSignificantBits() ^ salt.hashCode());
    }

    private static void showTitle(PlayerRef playerRef, String title, String subtitle) {
        EventTitleUtil.showEventTitleToPlayer(playerRef, Message.raw(title), Message.raw(subtitle), false);
    }

    @FunctionalInterface
    private interface PlayerWorldAction {
        void accept(PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> playerRefComponent);
    }
}
