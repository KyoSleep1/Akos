package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin.WarpComponent;
import com.hypixel.hytale.protocol.SoundCategory;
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
import com.hypixel.hytale.server.core.inventory.ActiveSlotInventoryComponent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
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
    private static final String EMPTY_SEARCH_RESULT = "You couldn't find anything useful";
    private static final String VISCERAL_BLOCK_PROMPT = "Feed the Visceral Door with organs";
    private static final String COMPLETION_TITLE = "Objective Complete";
    private static final String COMPLETION_SUBTITLE = "All organs delivered";
    private static final String BODY_OPEN_SOUND_ID = "AKOS_SFX_Visceral_Cut2";
    private static final String BODY_OPEN_PARTICLE_ID = "AKOS_PFX_Blood_Burst";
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
        validateThreats();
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
        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
        GamePlayerUtil.forRegisteredPlayer(session, InfestedSystem::applyJumpBlock);
    }

    public static void stopSession(GameSession session, InfestedState state) {
        findStateWorld(state).ifPresent(world -> {
            removeSpawnedThreats(world, state);
        });

        InfestedObjectiveHudService.removeSessionHud(session);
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
        playBodyOpenEffects(bodyState, store);
        openCorpse(world, bodyState);
        saveAndUpdate(session, state);
    }

    public static void handleVisceralBlockInteraction(
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        InteractionContext context
    ) {
        if (context == null) {
            return;
        }

        ItemStack heldItem = context.getHeldItem();
        OrganType organType = OrganType.fromItemId(heldItem == null ? null : heldItem.getItemId()).orElse(null);

        if (organType == null) {
            playerRef.sendMessage(Message.raw(VISCERAL_BLOCK_PROMPT));
            return;
        }

        if (state.isOrganPlaced(organType)) {
            playerRef.sendMessage(Message.raw("That organ has already been delivered."));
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

        if (state.allOrgansPlaced()) {
            completeFromFinalOrgan(session, state);
            return;
        }

        announceRemainingOrgans(session, state);
        saveAndUpdate(session, state);
    }

    public static void handleVisceralBlockPunchInteraction(
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return;
        }

        ItemStack heldItem = GameInventoryUtil.getHeldItem(store, playerRefComponent);
        OrganType organType = OrganType.fromItemId(heldItem == null ? null : heldItem.getItemId()).orElse(null);

        if (organType == null) {
            playerRef.sendMessage(Message.raw(VISCERAL_BLOCK_PROMPT));
            return;
        }

        if (state.isOrganPlaced(organType)) {
            playerRef.sendMessage(Message.raw("That organ has already been delivered."));
            return;
        }

        if (!removeOneHeldItem(store, playerRefComponent, organType.itemId())) {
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

        if (state.allOrgansPlaced()) {
            completeFromFinalOrgan(session, state);
            return;
        }

        announceRemainingOrgans(session, state);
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

    public static boolean removeOneHeldItem(
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return false;
        }

        for (ActiveSlotInventoryComponent component : activeSlotComponents(store, playerRefComponent)) {
            if (component == null || component.getInventory() == null) {
                continue;
            }

            short activeSlot = component.getActiveSlot();

            if (activeSlot < 0) {
                continue;
            }

            ItemStack activeItem = component.getActiveItem();

            if (isNotItem(activeItem, itemId)) {
                continue;
            }

            ItemStackSlotTransaction transaction = component.getInventory().removeItemStackFromSlot(
                activeSlot,
                new ItemStack(itemId, 1),
                1
            );

            if (transaction.succeeded()) {
                return true;
            }
        }

        return false;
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

    private static void placeArenaBlocks(World world, InfestedState state) {
        world.execute(() -> {
            placeContainers(world, state);
            placeCorpseBlocks(world, state);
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

    private static void giveItem(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String itemId
    ) {
        ItemStackTransaction transaction = Player.giveItem(new ItemStack(itemId, 1), playerRefComponent, store);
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

        disableJump(movementManager.getSettings());
        disableJump(movementManager.getDefaultSettings());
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

    private static void disableJump(MovementSettings settings) {
        if (settings == null) {
            return;
        }

        settings.jumpForce = 0.0F;
        settings.swimJumpForce = 0.0F;
        settings.fallJumpForce = 0.0F;
        settings.variableJumpFallForce = 0.0F;
        settings.jumpBufferDuration = 0.0F;
        settings.jumpBufferMaxYVelocity = 0.0F;
        settings.autoJumpDisableJumping = true;
    }

    private static void saveAndUpdate(GameSession session, InfestedState state) {
        state.save(session);
        GameManager.saveNow();
        InfestedObjectiveHudService.showOrUpdateSessionHud(session, state);
    }

    private static ActiveSlotInventoryComponent[] activeSlotComponents(
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        return new ActiveSlotInventoryComponent[] {
            store.getComponent(playerRefComponent, InventoryComponent.Hotbar.getComponentType()),
            store.getComponent(playerRefComponent, InventoryComponent.Tool.getComponentType()),
            store.getComponent(playerRefComponent, InventoryComponent.Utility.getComponentType())
        };
    }

    private static void announceRemainingOrgans(GameSession session, InfestedState state) {
        if (state.allOrgansPlaced()) {
            GamePlayerUtil.sendToRegisteredPlayers(session, "All organs delivered. Escape.");
            return;
        }

        String remaining = state.getRemainingOrgans().stream()
            .map(InfestedSystem::formatOrganName)
            .collect(java.util.stream.Collectors.joining(", "));

        GamePlayerUtil.sendToRegisteredPlayers(session, "Organs remaining: " + remaining);
    }

    private static String formatOrganName(OrganType organType) {
        String lower = organType.name().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static void playBodyOpenEffects(BodyState bodyState, Store<EntityStore> store) {
        Vector3d effectPosition = new Vector3d(
            bodyState.getBlockPosition().x() + 0.5D,
            bodyState.getBlockPosition().y() + 0.5D,
            bodyState.getBlockPosition().z() + 0.5D
        );
        int soundIndex = SoundEvent.getAssetMap().getIndexOrDefault(BODY_OPEN_SOUND_ID, SoundEvent.EMPTY_ID);

        if (soundIndex != SoundEvent.EMPTY_ID) {
            SoundUtil.playSoundEvent3d(soundIndex, SoundCategory.SFX, effectPosition, store);
        }

        ParticleUtil.spawnParticleEffect(BODY_OPEN_PARTICLE_ID, effectPosition, store);
    }

    private static void completeFromFinalOrgan(GameSession session, InfestedState state) {
        state.markCompletionTriggered("organs_complete", session.getAccumulatedActiveTime().toSeconds());
        state.save(session);
        GameManager.saveNow();
        GamePlayerUtil.sendToRegisteredPlayers(session, "All organs delivered.");
        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) ->
            GamePlayerUtil.showTitle(playerRef, COMPLETION_TITLE, COMPLETION_SUBTITLE));
        sendCompletionMessage(session);
        GameManager.complete(com.lynnaris.akos.game.history.MatchResult.COMPLETED);
    }

    private static java.util.Optional<World> findStateWorld(InfestedState state) {
        return GameWorldUtil.findWorld(state.getWorldId());
    }

    private static void logWarning(String message, RuntimeException exception) {
        LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " " + message + " " + exception.getMessage());
    }
}
