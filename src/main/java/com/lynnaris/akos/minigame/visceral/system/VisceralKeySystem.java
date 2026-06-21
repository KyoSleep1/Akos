package com.lynnaris.akos.minigame.visceral.system;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin.WarpComponent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.inventory.PlayerInventorySection;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.game.util.damage.GameDamageUtil;
import com.lynnaris.akos.game.util.inventory.GameInventoryUtil;
import com.lynnaris.akos.game.util.item.GameItemUtil;
import com.lynnaris.akos.game.util.player.GamePlayerUtil;
import com.lynnaris.akos.game.util.teleport.GameTeleportUtil;
import com.lynnaris.akos.game.util.teleport.GameWarpUtil;
import com.lynnaris.akos.game.util.world.GameWorldUtil;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyArenaConfig;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyConfig;
import com.lynnaris.akos.minigame.visceral.state.BodyState;
import com.lynnaris.akos.minigame.visceral.state.VisceralKeyState;
import com.lynnaris.akos.minigame.visceral.util.VisceralKeyBlockUtil;
import java.util.Set;
import org.joml.Vector3ic;

public final class VisceralKeySystem {

    private static final String ENVIRONMENT_DAMAGE_CAUSE_ID = "environment";
    private static final String SPAWN_WARP_ID = "first";
    private static final PlayerInventorySection[] GAME_INVENTORY_SECTIONS = {
        PlayerInventorySection.HOTBAR,
        PlayerInventorySection.TOOLS,
        PlayerInventorySection.UTILITY,
        PlayerInventorySection.STORAGE,
        PlayerInventorySection.BACKPACK
    };

    private VisceralKeySystem() {
    }

    public static void validateStartReadiness(VisceralKeyConfig config) {
        final VisceralKeyArenaConfig arenaConfig = config.arenaConfig();
        VisceralKeyBlockUtil.validateCorpseBlocks();
        requireWarpComponent();
        GameItemUtil.validateItems(VisceralKeyAssets.gameItemIds());
        validateDoorBlock(arenaConfig.doorOpenState());
    }

    private static WarpComponent requireWarpComponent() {
        return GameWarpUtil.requireWarp(SPAWN_WARP_ID);
    }

    private static void validateDoorBlock(String openState) {
        GameBlockUtil.requireBlockStateVariant(VisceralKeyAssets.DOOR_BLOCK_ID, openState);
    }

    public static void startSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        final WarpComponent spawnWarp = requireWarpComponent();
        final World spawnWorld = GameWarpUtil.requireWarpWorld(spawnWarp);
        state.setWorldId(spawnWorld.getWorldConfig().getUuid());
        state.save(session);

        placeCorpseBlocks(spawnWorld, state);

        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            cleanupGameItems(playerRef, store, playerRefComponent);
            giveItem(playerRef, store, playerRefComponent, VisceralKeyAssets.KNIFE_ITEM_ID);
            GameTeleportUtil.teleportToWarp(playerRef, store, playerRefComponent, spawnWarp);
            GamePlayerUtil.showTitle(playerRef, "Visceral Key", "Find the organs and open the flesh door.");
        });
    }

    public static void restoreSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        World world = findStateWorld(state)
            .orElseGet(() -> GameWarpUtil.requireWarpWorld(requireWarpComponent()));

        placeCorpseBlocks(world, state);

        if (state.isDoorOpened()) {
            openDoor(world, config.arenaConfig());
        }
    }

    public static void stopSession(GameSession session, VisceralKeyState state, VisceralKeyConfig config) {
        findStateWorld(state).ifPresent(world -> {
            closeDoor(world, config.arenaConfig());
        });

        GamePlayerUtil.forRegisteredPlayer(session, VisceralKeySystem::cleanupGameItems);
    }

    public static void returnPlayersToSpawn(GameSession session) {
        GamePlayerUtil.forRegisteredPlayer(session, GameTeleportUtil::teleportToWorldSpawn);
    }

    public static void teleportReconnectedPlayer(PlayerSessionState playerState, VisceralKeyConfig config) {
        WarpComponent spawnWarp = requireWarpComponent();
        PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

        if (playerRef == null) {
            return;
        }

        GamePlayerUtil.forPlayer(playerRef, (resolvedRef, store, playerRefComponent) -> {
            GameTeleportUtil.teleportToWarp(
                resolvedRef,
                store,
                playerRefComponent,
                spawnWarp
            );
        });
    }

    public static boolean giveLoot(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        return giveItem(playerRef, store, playerRefComponent, itemId);
    }

    public static boolean removeOneHeldItem(InteractionContext context, String itemId) {
        ItemContainer heldItemContainer = context.getHeldItemContainer();

        if (heldItemContainer == null) {
            return false;
        }

        short heldItemSlot = context.getHeldItemSlot();
        ItemStack heldItem = heldItemContainer.getItemStack(heldItemSlot);

        if (isNotItem(heldItem, itemId)) {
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

    public static void openCorpse(World world, BodyState bodyState) {
        VisceralKeyBlockUtil.placeOpenCorpsePoseStateVariant(
            world,
            bodyState.getBlockPosition(),
            bodyState.getPoseNumber()
        );
    }

    public static void handleBodyInteraction(
        GameSession session,
        VisceralKeyState state,
        BodyState bodyState,
        PlayerRef playerRef,
        Store<EntityStore> store,
        boolean requiresKnife
    ) {
        ItemStack heldItem = GameInventoryUtil.getHeldItem(store, playerRef.getReference());

        if (requiresKnife && isNotItem(heldItem, VisceralKeyAssets.KNIFE_ITEM_ID)) {
            playerRef.sendMessage(Message.raw("You need a Knife to cut this body open."));
            return;
        }

        if (bodyState.isOpened()) {
            playerRef.sendMessage(Message.raw("This body has already been searched."));
            return;
        }

        state.markBodyOpened(bodyState.getBodyId(), playerRef.getUuid());
        boolean granted = giveLoot(
            playerRef,
            store,
            playerRef.getReference(),
            bodyState.getLootItemId()
        );

        state.save(session);
        GameManager.saveNow();

        World world = store.getExternalData().getWorld();
        openCorpse(world, bodyState);

        if (granted) {
            playerRef.sendMessage(Message.raw("Found " + bodyState.getLootItemId() + "."));
            return;
        }

        playerRef.sendMessage(Message.raw("Body opened, but loot could not be added to inventory. Reinstall the map."));
    }

    public static void openDoor(GameSession session, VisceralKeyState state, VisceralKeyArenaConfig arenaConfig) {
        findStateWorld(state).ifPresent(world -> openDoor(world, arenaConfig));
    }

    public static void killAliveRegisteredPlayers(GameSession session) {
        DamageCause environmentDamage = requireDamageCause();

        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            if (!playerState.isAlive()) {
                continue;
            }

            session.markPlayerDead(playerState.getPlayerId());
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef == null) {
                continue;
            }

            GamePlayerUtil.forPlayer(playerRef, (_, store,
                playerRefComponent) -> DamageSystems.executeDamage(
                playerRefComponent,
                store,
                new Damage(Damage.NULL_SOURCE, environmentDamage, Float.MAX_VALUE)
            ));
        }
    }

    private static DamageCause requireDamageCause() {
        return GameDamageUtil.requireDamageCause(ENVIRONMENT_DAMAGE_CAUSE_ID);
    }

    public static void sendToRegisteredPlayers(GameSession session, String message) {
        GamePlayerUtil.sendToRegisteredPlayers(session, message);
    }

    public static void warnRegisteredPlayers(GameSession session, int remainingSeconds) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            final PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());
            if (playerRef == null) {
                continue;
            }

            GamePlayerUtil.showTitle(playerRef, "The final minute approaches...",
                remainingSeconds + " seconds remain.");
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

    public static boolean isNotItem(ItemStack itemStack, String itemId) {
        return itemStack == null
            || itemStack.isEmpty()
            || !itemId.equals(itemStack.getItemId());
    }

    public static boolean isVisceralKeyItem(ItemStack itemStack) {
        return itemStack != null
            && !itemStack.isEmpty()
            && VisceralKeyAssets.isGameItem(itemStack.getItemId());
    }

    private static void placeCorpseBlocks(World world, VisceralKeyState state) {
        world.execute(() -> {
            for (BodyState bodyState : state.getBodies()) {
                placeCorpseBlock(world, bodyState);
            }
        });
    }

    private static void placeCorpseBlock(World world, BodyState bodyState) {
        VisceralKeyBlockUtil.placeCorpsePoseStateVariant(world, bodyState.getBlockPosition(), bodyState.getPoseNumber());
    }

    private static void clearCorpseBlocks(World world, VisceralKeyState state) {
        world.execute(() -> {
            for (BodyState bodyState : state.getBodies()) {
                GameBlockUtil.setPlacedBlockType(world, bodyState.getBlockPosition(), BlockType.EMPTY, "Corpse");
            }
        });
    }

    private static void openDoor(World world, VisceralKeyArenaConfig arenaConfig) {
        world.execute(() -> GameBlockUtil.setPlacedBlockState(
            world,
            arenaConfig.doorPosition(),
            VisceralKeyAssets.DOOR_BLOCK_ID,
            arenaConfig.doorOpenState(),
            "Door"
        ));
    }

    private static void closeDoor(World world, VisceralKeyArenaConfig arenaConfig) {
        world.execute(() -> setDoorBlock(
            world,
            arenaConfig.doorPosition(),
            GameBlockUtil.requirePlaceableBlockType(VisceralKeyAssets.DOOR_BLOCK_ID)
        ));
    }

    private static void setDoorBlock(World world, Vector3ic position, BlockType blockType) {
        GameBlockUtil.setPlacedBlockType(world, position, blockType, "Door");
    }

    private static java.util.Optional<World> findStateWorld(VisceralKeyState state) {
        return GameWorldUtil.findWorld(state.getWorldId());
    }

    private static void cleanupGameItems(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        for (PlayerInventorySection section : GAME_INVENTORY_SECTIONS) {
            cleanContainer(GameInventoryUtil.getInventoryContainer(store, playerRefComponent, section));
        }
    }

    private static void cleanContainer(ItemContainer container) {
        if (container == null) {
            return;
        }

        container.replaceAll((_, itemStack) -> isVisceralKeyItem(itemStack) ? ItemStack.EMPTY : itemStack);
    }

    private static boolean giveItem(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        ItemStackTransaction transaction = Player.giveItem(new ItemStack(itemId, 1), playerRefComponent, store);

        if (!transaction.succeeded()) {
            playerRef.sendMessage(Message.raw("Could not give " + itemId + ". Check inventory space."));
        }

        return transaction.succeeded();
    }
}
