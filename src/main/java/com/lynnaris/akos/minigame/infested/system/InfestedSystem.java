package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin.WarpComponent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.protocol.MovementSettings;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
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
import com.hypixel.hytale.server.core.universe.world.npc.INonPlayerCharacter;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.inventory.PlayerInventorySection;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.game.util.damage.GameDamageUtil;
import com.lynnaris.akos.game.util.inventory.GameInventoryUtil;
import com.lynnaris.akos.game.util.item.GameItemUtil;
import com.lynnaris.akos.game.util.player.GamePlayerUtil;
import com.lynnaris.akos.game.util.teleport.GameTeleportUtil;
import com.lynnaris.akos.game.util.teleport.GameWarpUtil;
import com.lynnaris.akos.game.util.world.GameWorldUtil;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import com.lynnaris.akos.minigame.infested.config.InfestedAssets;
import com.lynnaris.akos.minigame.infested.hud.InfestedObjectiveHudService;
import com.lynnaris.akos.minigame.infested.state.BodyState;
import com.lynnaris.akos.minigame.infested.state.DoorClosureState;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.state.OrganType;
import com.lynnaris.akos.minigame.infested.state.SearchableContainerState;
import com.lynnaris.akos.minigame.infested.state.ThreatSpawnState;
import com.lynnaris.akos.minigame.infested.util.InfestedBlockUtil;
import it.unimi.dsi.fastutil.Pair;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import org.joml.Vector3d;

public final class InfestedSystem {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final String ENVIRONMENT_DAMAGE_CAUSE_ID = "environment";
    private static final String ACCESS_DOOR_REJECTION = "You need an Access Card to access this zone";
    private static final String EMPTY_SEARCH_RESULT = "You couldn't find anything useful";
    private static final int DOORS_CLOSED_PER_ORGAN = 4;
    private static final PlayerInventorySection[] GAME_INVENTORY_SECTIONS = {
        PlayerInventorySection.HOTBAR,
        PlayerInventorySection.TOOLS,
        PlayerInventorySection.UTILITY,
        PlayerInventorySection.STORAGE,
        PlayerInventorySection.BACKPACK
    };

    private InfestedSystem() {
    }

    public static void validateStartReadiness() {
        GameWarpUtil.requireWarp(InfestedArena.FIRST_WARP_ID);
        GameWarpUtil.requireWarp(InfestedArena.SECOND_WARP_ID);
        GameItemUtil.validateItems(InfestedAssets.gameItemIds());
        InfestedBlockUtil.validateSearchableBlocks();
        InfestedBlockUtil.validateCorpseBlocks();
        InfestedBlockUtil.validateVisceralDoorStates();
        validateThreats();
        tryValidateShipDoorStates();
    }

    public static void startSession(GameSession session, InfestedState state) {
        WarpComponent firstWarp = GameWarpUtil.requireWarp(InfestedArena.FIRST_WARP_ID);
        World world = GameWarpUtil.requireWarpWorld(firstWarp);
        state.setWorldId(world.getWorldConfig().getUuid());
        state.clearZonePresence();
        state.save(session);

        placeArenaBlocks(world, state);
        spawnThreatsForZone(session, state, world, 1);

        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            cleanupGameItems(playerRef, store, playerRefComponent);
            applyJumpBlock(playerRef, store, playerRefComponent);
            GameTeleportUtil.teleportToWarp(playerRef, store, playerRefComponent, firstWarp);
            GamePlayerUtil.showTitle(playerRef, "Escape from the Ship", "Escape as fast as possible");
        });

        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
    }

    public static void restoreSession(GameSession session, InfestedState state) {
        World world = findStateWorld(state)
            .orElseGet(() -> GameWarpUtil.requireWarpWorld(GameWarpUtil.requireWarp(InfestedArena.FIRST_WARP_ID)));

        placeArenaBlocks(world, state);
        restoreDoorStates(world, state);
        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
        GamePlayerUtil.forRegisteredPlayer(session, InfestedSystem::applyJumpBlock);
    }

    public static void stopSession(GameSession session, InfestedState state) {
        findStateWorld(state).ifPresent(world -> {
            resetTemporaryDoors(world, state);
            removeSpawnedThreats(world, state);
        });

        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            cleanupGameItems(playerRef, store, playerRefComponent);
            resetMovement(playerRef, store, playerRefComponent);
        });

        InfestedObjectiveHudService.showLobbyHudForSessionPlayers(session, session.getAccumulatedActiveTime());
    }

    public static void refreshSessionHudAndMovement(GameSession session, InfestedState state) {
        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            PlayerSessionState playerState = session.findPlayer(playerRef.getUuid()).orElse(null);

            if (playerState != null && playerState.isAlive()) {
                applyJumpBlock(playerRef, store, playerRefComponent);
            }
        });
    }

    public static void returnPlayersToSpawn(GameSession session) {
        GamePlayerUtil.forRegisteredPlayer(session, GameTeleportUtil::teleportToWorldSpawn);
    }

    public static void teleportReconnectedPlayer(GameSession session, InfestedState state, PlayerSessionState playerState) {
        PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

        if (playerRef == null) {
            return;
        }

        if (!playerState.isAlive()) {
            GamePlayerUtil.forPlayer(playerRef, GameTeleportUtil::teleportToWorldSpawn);
            InfestedObjectiveHudService.showLobbyHud(playerRef);
            return;
        }

        WarpComponent targetWarp = GameWarpUtil.requireWarp(
            state.isZoneTwoReached() ? InfestedArena.SECOND_WARP_ID : InfestedArena.FIRST_WARP_ID
        );

        GamePlayerUtil.forPlayer(playerRef, (resolvedRef, store, playerRefComponent) -> {
            cleanupGameItems(resolvedRef, store, playerRefComponent);
            applyJumpBlock(resolvedRef, store, playerRefComponent);
            GameTeleportUtil.teleportToWarp(resolvedRef, store, playerRefComponent, targetWarp);
        });

        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
    }

    public static void handleContainerInteraction(
        GameSession session,
        InfestedState state,
        SearchableContainerState containerState,
        PlayerRef playerRef,
        Store<EntityStore> store
    ) {
        if (containerState.isOpened()) {
            playerRef.sendMessage(Message.raw(EMPTY_SEARCH_RESULT));
            return;
        }

        state.markContainerOpened(
            containerState.getContainerId(),
            playerRef.getUuid(),
            session.getAccumulatedActiveTime().toSeconds()
        );

        if (containerState.containsAccessCard()) {
            giveItem(playerRef, store, playerRef.getReference(), InfestedAssets.ACCESS_CARD_ITEM_ID);
        } else {
            playerRef.sendMessage(Message.raw(EMPTY_SEARCH_RESULT));
        }

        World world = store.getExternalData().getWorld();
        openContainer(world, containerState);
        saveAndUpdate(session, state);
    }

    public static void handleAccessDoorInteraction(
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        InteractionContext context
    ) {
        if (context == null || state.isAccessDoorOpened()) {
            return;
        }

        ItemStack heldItem = context.getHeldItem();

        if (isNotItem(heldItem, InfestedAssets.ACCESS_CARD_ITEM_ID)) {
            playerRef.sendMessage(Message.raw(ACCESS_DOOR_REJECTION));
            return;
        }

        if (!removeOneHeldItem(context, InfestedAssets.ACCESS_CARD_ITEM_ID)) {
            playerRef.sendMessage(Message.raw(ACCESS_DOOR_REJECTION));
            return;
        }

        state.markAccessDoorOpened();
        state.setCurrentObjectiveKey(InfestedState.OBJECTIVE_REACH_ZONE_TWO);
        openAccessDoor(state);
        saveAndUpdate(session, state);
    }

    public static void handleBodyInteraction(
        GameSession session,
        InfestedState state,
        BodyState bodyState,
        PlayerRef playerRef,
        Store<EntityStore> store
    ) {
        if (bodyState.isOpened()) {
            playerRef.sendMessage(Message.raw(EMPTY_SEARCH_RESULT));
            return;
        }

        state.markBodyOpened(bodyState.getBodyId(), playerRef.getUuid(), session.getAccumulatedActiveTime().toSeconds());

        if (bodyState.hasOrgan()) {
            giveItem(playerRef, store, playerRef.getReference(), bodyState.getOrganType().itemId());
        } else {
            playerRef.sendMessage(Message.raw(EMPTY_SEARCH_RESULT));
        }

        World world = store.getExternalData().getWorld();
        openCorpse(world, bodyState);
        saveAndUpdate(session, state);
    }

    public static void handleVisceralDoorInteraction(
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        InteractionContext context
    ) {
        if (context == null || state.isVisceralDoorOpened()) {
            return;
        }

        ItemStack heldItem = context.getHeldItem();
        OrganType organType = OrganType.fromItemId(heldItem == null ? null : heldItem.getItemId()).orElse(null);

        if (organType == null || state.getDoorOrgans().get(organType).isFilled()) {
            return;
        }

        if (!removeOneHeldItem(context, organType.itemId())) {
            return;
        }

        boolean placed = state.markOrganPlaced(
            organType,
            playerRef.getUuid(),
            session.getAccumulatedActiveTime().toSeconds()
        );

        if (!placed) {
            return;
        }

        closeNextRandomDoors(state);
        updateVisceralDoor(state);
        saveAndUpdate(session, state);
    }

    public static void transitionToZoneTwo(GameSession session, InfestedState state) {
        if (state.isZoneTwoReached()) {
            return;
        }

        state.markZoneTwoReached();
        state.setCurrentObjectiveKey(InfestedState.OBJECTIVE_FIND_ORGANS);

        WarpComponent secondWarp = GameWarpUtil.requireWarp(InfestedArena.SECOND_WARP_ID);
        World world = GameWarpUtil.requireWarpWorld(secondWarp);
        state.setWorldId(world.getWorldConfig().getUuid());
        spawnThreatsForZone(session, state, world, 2);

        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            PlayerSessionState playerState = session.findPlayer(playerRef.getUuid()).orElse(null);

            if (playerState != null && playerState.isAlive()) {
                GameTeleportUtil.teleportToWarp(playerRef, store, playerRefComponent, secondWarp);
                applyJumpBlock(playerRef, store, playerRefComponent);
            }
        });

        saveAndUpdate(session, state);
    }

    public static boolean isAllowedCompletionTrigger(String triggerId) {
        if (triggerId == null || triggerId.isBlank()) {
            return false;
        }

        return triggerId.startsWith("debug:") || InfestedArena.COMPLETION_TRIGGER_IDS.contains(triggerId);
    }

    public static void sendCompletionMessage(GameSession session) {
        GamePlayerUtil.sendToRegisteredPlayers(
            session,
            "Escaped in " + InfestedObjectiveHudService.formatDuration(session.getAccumulatedActiveTime())
        );
    }

    public static void sendFailureMessage(GameSession session) {
        GamePlayerUtil.sendToRegisteredPlayers(
            session,
            "Everyone died after " + InfestedObjectiveHudService.formatDuration(session.getAccumulatedActiveTime())
        );
    }

    public static void killAliveRegisteredPlayers(GameSession session) {
        DamageCause environmentDamage = GameDamageUtil.requireDamageCause(ENVIRONMENT_DAMAGE_CAUSE_ID);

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

    public static boolean isNotItem(ItemStack itemStack, String itemId) {
        return itemStack == null
            || itemStack.isEmpty()
            || !itemId.equals(itemStack.getItemId());
    }

    public static boolean isInfestedItem(ItemStack itemStack) {
        return itemStack != null
            && !itemStack.isEmpty()
            && InfestedAssets.isGameItem(itemStack.getItemId());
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

    private static void validateThreats() {
        NPCPlugin npcPlugin = NPCPlugin.get();

        for (String roleId : Set.of(
            InfestedAssets.LIVING_CORPSE_NORMAL_ID,
            InfestedAssets.LIVING_CORPSE_FAST_ID,
            InfestedAssets.LIVING_CORPSE_SLOW_ID
        )) {
            npcPlugin.validateSpawnableRole(roleId);
        }
    }

    private static void tryValidateShipDoorStates() {
        try {
            GameBlockUtil.requireBlockStateVariant(InfestedAssets.SHIP_DOOR_BLOCK_ID, InfestedAssets.DOOR_OPEN_STATE);
            GameBlockUtil.requireBlockStateVariant(InfestedAssets.SHIP_DOOR_BLOCK_ID, InfestedAssets.DOOR_BLOCKED_STATE);
        } catch (RuntimeException exception) {
            logWarning("Ship door block/state validation failed. Update InfestedAssets.SHIP_DOOR_BLOCK_ID if needed.", exception);
        }
    }

    private static void placeArenaBlocks(World world, InfestedState state) {
        world.execute(() -> {
            resetTemporaryDoors(world, state);
            placeContainers(world, state);
            placeCorpseBlocks(world, state);
            placeVisceralDoor(world, state);
        });
    }

    private static void restoreDoorStates(World world, InfestedState state) {
        world.execute(() -> {
            if (state.isAccessDoorOpened()) {
                tryPlaceShipDoorState(world, InfestedArena.ACCESS_DOOR_POSITION, InfestedAssets.DOOR_OPEN_STATE);
            }

            for (DoorClosureState doorClosureState : state.getDoorClosures()) {
                if (doorClosureState.isBlocked()) {
                    tryPlaceShipDoorState(world, doorClosureState.getBlockPosition(), InfestedAssets.DOOR_BLOCKED_STATE);
                }
            }
        });
    }

    private static void placeContainers(World world, InfestedState state) {
        for (SearchableContainerState containerState : state.getContainers()) {
            openOrCloseContainer(world, containerState);
        }
    }

    private static void openOrCloseContainer(World world, SearchableContainerState containerState) {
        InfestedBlockUtil.placeContainer(
            world,
            containerState.getBlockPosition(),
            containerState.isOpened()
                ? containerState.getContainerType().openBlockId()
                : containerState.getContainerType().closedBlockId()
        );
    }

    private static void openContainer(World world, SearchableContainerState containerState) {
        world.execute(() -> InfestedBlockUtil.placeContainer(
            world,
            containerState.getBlockPosition(),
            containerState.getContainerType().openBlockId()
        ));
    }

    private static void placeCorpseBlocks(World world, InfestedState state) {
        for (BodyState bodyState : state.getBodies()) {
            if (bodyState.isOpened()) {
                InfestedBlockUtil.placeOpenCorpsePoseStateVariant(
                    world,
                    bodyState.getBlockPosition(),
                    bodyState.getPoseNumber()
                );
                continue;
            }

            InfestedBlockUtil.placeCorpsePoseStateVariant(world, bodyState.getBlockPosition(), bodyState.getPoseNumber());
        }
    }

    private static void openCorpse(World world, BodyState bodyState) {
        world.execute(() -> InfestedBlockUtil.placeOpenCorpsePoseStateVariant(
            world,
            bodyState.getBlockPosition(),
            bodyState.getPoseNumber()
        ));
    }

    private static void placeVisceralDoor(World world, InfestedState state) {
        int placedOrganCount = state.getPlacedOrganCount();

        if (placedOrganCount <= 0) {
            InfestedBlockUtil.placeVisceralDoorBase(world, InfestedArena.VISCERAL_DOOR_POSITION);
            return;
        }

        InfestedBlockUtil.placeVisceralDoorStage(
            world,
            InfestedArena.VISCERAL_DOOR_POSITION,
            Math.min(placedOrganCount, 4)
        );
    }

    private static void updateVisceralDoor(InfestedState state) {
        findStateWorld(state).ifPresent(world -> world.execute(() -> placeVisceralDoor(world, state)));
    }

    private static void openAccessDoor(InfestedState state) {
        findStateWorld(state).ifPresent(world ->
            world.execute(() -> tryPlaceShipDoorState(world, InfestedArena.ACCESS_DOOR_POSITION, InfestedAssets.DOOR_OPEN_STATE)));
    }

    private static void closeNextRandomDoors(InfestedState state) {
        for (DoorClosureState doorClosureState : state.claimNextDoorClosureBatch(DOORS_CLOSED_PER_ORGAN)) {
            findStateWorld(state).ifPresent(world -> world.execute(() ->
                tryPlaceShipDoorState(world, doorClosureState.getBlockPosition(), InfestedAssets.DOOR_BLOCKED_STATE)));
        }
    }

    private static void resetTemporaryDoors(World world, InfestedState state) {
        tryPlaceShipDoorBase(world, InfestedArena.ACCESS_DOOR_POSITION);

        for (DoorClosureState doorClosureState : state.getDoorClosures()) {
            tryPlaceShipDoorBase(world, doorClosureState.getBlockPosition());
        }
    }

    private static void tryPlaceShipDoorState(World world, org.joml.Vector3ic position, String stateId) {
        try {
            InfestedBlockUtil.placeShipDoorState(world, position, stateId);
        } catch (RuntimeException exception) {
            logWarning("Could not set ship door state '" + stateId + "' at " + position + ".", exception);
        }
    }

    private static void tryPlaceShipDoorBase(World world, org.joml.Vector3ic position) {
        try {
            InfestedBlockUtil.placeShipDoorBase(world, position);
        } catch (RuntimeException exception) {
            logWarning("Could not reset ship door at " + position + ".", exception);
        }
    }

    private static void spawnThreatsForZone(GameSession session, InfestedState state, World world, int zone) {
        world.execute(() -> {
            Store<EntityStore> store = world.getEntityStore().getStore();
            NPCPlugin npcPlugin = NPCPlugin.get();

            for (ThreatSpawnState threatSpawnState : state.getThreatSpawnsForZone(zone)) {
                if (threatSpawnState.isSpawned()) {
                    continue;
                }

                try {
                    Pair<Ref<EntityStore>, INonPlayerCharacter> spawned = npcPlugin.spawnNPC(
                        store,
                        threatSpawnState.getEntityId(),
                        null,
                        new Vector3d(
                            threatSpawnState.getSpawnPosition().x() + 0.5D,
                            threatSpawnState.getSpawnPosition().y(),
                            threatSpawnState.getSpawnPosition().z() + 0.5D
                        ),
                        new Rotation3f()
                    );

                    if (spawned == null || spawned.first() == null) {
                        continue;
                    }

                    UUIDComponent uuidComponent = store.getComponent(spawned.first(), UUIDComponent.getComponentType());
                    state.markThreatSpawned(
                        threatSpawnState.getThreatId(),
                        uuidComponent == null ? null : uuidComponent.getUuid()
                    );
                } catch (RuntimeException exception) {
                    logWarning("Could not spawn threat '" + threatSpawnState.getEntityId() + "'.", exception);
                }
            }

            state.save(session);
        });
    }

    private static void removeSpawnedThreats(World world, InfestedState state) {
        world.execute(() -> {
            Store<EntityStore> store = world.getEntityStore().getStore();

            for (ThreatSpawnState threatSpawnState : state.getThreatSpawns()) {
                UUID entityUuid = threatSpawnState.getSpawnedEntityUuid();

                if (entityUuid == null) {
                    continue;
                }

                Ref<EntityStore> entityRef = world.getEntityRef(entityUuid);

                if (entityRef != null && entityRef.isValid()) {
                    store.removeEntity(entityRef, RemoveReason.REMOVE);
                }

                threatSpawnState.clearSpawned();
            }
        });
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

        container.replaceAll((_, itemStack) -> isInfestedItem(itemStack) ? ItemStack.EMPTY : itemStack);
    }

    private static boolean giveItem(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        ItemStackTransaction transaction = Player.giveItem(new ItemStack(itemId, 1), playerRefComponent, store);
        return transaction.succeeded();
    }

    private static void applyJumpBlock(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        MovementManager movementManager = store.getComponent(playerRefComponent, MovementManager.getComponentType());

        if (movementManager == null || movementManager.getSettings() == null) {
            return;
        }

        MovementSettings settings = movementManager.getSettings();
        settings.jumpForce = 0.0F;
        settings.swimJumpForce = 0.0F;
        settings.fallJumpForce = 0.0F;
        settings.jumpBufferDuration = 0.0F;
        settings.jumpBufferMaxYVelocity = 0.0F;
        settings.autoJumpDisableJumping = true;
        movementManager.update(playerRef.getPacketHandler());
    }

    private static void resetMovement(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        MovementManager movementManager = store.getComponent(playerRefComponent, MovementManager.getComponentType());

        if (movementManager != null) {
            movementManager.resetDefaultsAndUpdate(playerRefComponent, store);
        }
    }

    private static void saveAndUpdate(GameSession session, InfestedState state) {
        state.save(session);
        GameManager.saveNow();
        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
    }

    private static java.util.Optional<World> findStateWorld(InfestedState state) {
        return GameWorldUtil.findWorld(state.getWorldId());
    }

    private static void logWarning(String message, RuntimeException exception) {
        LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " " + message + " " + exception.getMessage());
    }
}
