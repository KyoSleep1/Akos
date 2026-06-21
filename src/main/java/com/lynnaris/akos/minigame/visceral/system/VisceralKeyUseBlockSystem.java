package com.lynnaris.akos.minigame.visceral.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.UseBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.game.util.inventory.GameInventoryUtil;
import com.lynnaris.akos.minigame.visceral.VisceralKeyMinigame;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyConfig;
import com.lynnaris.akos.minigame.visceral.state.BodyState;
import com.lynnaris.akos.minigame.visceral.state.OrganType;
import com.lynnaris.akos.minigame.visceral.state.VisceralKeyState;
import java.util.Optional;
import java.util.logging.Level;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class VisceralKeyUseBlockSystem extends EntityEventSystem<EntityStore, UseBlockEvent.Pre> {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private final VisceralKeyConfig config = VisceralKeyConfig.defaults();

    public VisceralKeyUseBlockSystem() {
        super(UseBlockEvent.Pre.class);
    }

    @Override
    public void handle(
        int index,
        @NonNullDecl ArchetypeChunk<EntityStore> chunk,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl UseBlockEvent.Pre event
    ) {
        Optional<GameSession> currentSession = GameManager.getCurrentSession();

        if (currentSession.isEmpty()
            || GameManager.getCurrentState() != GameLifecycleState.RUNNING
            || !VisceralKeyMinigame.ID.equals(currentSession.get().getMinigameId())) {
            return;
        }

        GameSession session = currentSession.get();
        VisceralKeyState state = VisceralKeyState.load(session);
        PlayerRef playerRef = resolvePlayer(index, chunk, store, event.getContext());

        if (playerRef == null || session.findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        Optional<BodyState> bodyState = state.findBodyAt(event.getTargetBlock());

        if (bodyState.isPresent()) {
            event.setCancelled(true);
            handleBodyInteraction(session, state, bodyState.get(), playerRef, store);
            return;
        }

        if (GameBlockUtil.matches(config.arenaConfig().doorPosition(), event.getTargetBlock())) {
            event.setCancelled(true);
            handleDoorInteraction(session, state, playerRef, event.getContext());
        }
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Archetype.empty();
    }

    private void handleBodyInteraction(
        GameSession session,
        VisceralKeyState state,
        BodyState bodyState,
        PlayerRef playerRef,
        Store<EntityStore> store
    ) {
        ItemStack heldItem = GameInventoryUtil.getHeldItem(store, playerRef.getReference());

        if (VisceralKeySystem.isNotItem(heldItem, VisceralKeyAssets.KNIFE_ITEM_ID)) {
            playerRef.sendMessage(Message.raw("You need a Knife to cut this body open."));
            return;
        }

        if (bodyState.isOpened()) {
            playerRef.sendMessage(Message.raw("This body has already been searched."));
            return;
        }

        state.markBodyOpened(bodyState.getBodyId(), playerRef.getUuid());
        boolean granted = VisceralKeySystem.giveLoot(
            playerRef,
            store,
            playerRef.getReference(),
            bodyState.getLootItemId()
        );

        state.save(session);
        saveNow();

        World world = store.getExternalData().getWorld();
        VisceralKeySystem.openCorpse(world, bodyState);

        if (granted) {
            playerRef.sendMessage(Message.raw("Found " + bodyState.getLootItemId() + "."));
        } else {
            playerRef.sendMessage(Message.raw("Body opened, but loot could not be added to "
                + "inventory. Reinstall the map."));
        }
    }

    private void handleDoorInteraction(
        GameSession session,
        VisceralKeyState state,
        PlayerRef playerRef,
        InteractionContext context
    ) {
        if (context == null) {
            return;
        }

        ItemStack heldItem = context.getHeldItem();
        Optional<OrganType> organType = OrganType.fromItemId(heldItem == null ? null : heldItem.getItemId());

        if (organType.isEmpty()) {
            playerRef.sendMessage(Message.raw("The door rejects that offering."));
            return;
        }

        if (state.getDoorOrgans().get(organType.get()).isFilled()) {
            playerRef.sendMessage(Message.raw("That organ cavity is already full."));
            return;
        }

        if (!VisceralKeySystem.removeOneHeldItem(context, organType.get().itemId())) {
            playerRef.sendMessage(Message.raw("Could not consume the held organ."));
            return;
        }

        state.markOrganPlaced(organType.get(), playerRef.getUuid(), session.getAccumulatedActiveTime().toSeconds());

        if (state.isDoorOpened()) {
            VisceralKeySystem.openDoor(session, state, config.arenaConfig());
            playerRef.sendMessage(Message.raw("The flesh door opens. Proceed."));
        } else {
            playerRef.sendMessage(Message.raw("Placed " + organType.get().itemId() + "."));
        }

        state.save(session);
        saveNow();
    }

    private PlayerRef resolvePlayer(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        InteractionContext context
    ) {
        Ref<EntityStore> entityRef = context == null ? null : context.getEntity();

        if (entityRef == null) {
            entityRef = chunk.getReferenceTo(index);
        }

        Player player = store.getComponent(entityRef, Player.getComponentType());
        return player == null ? null : store.getComponent(entityRef, PlayerRef.getComponentType());
    }

    private void saveNow() {
        try {
            GameManager.saveNow();
        } catch (RuntimeException exception) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Could not save Visceral Key state.", exception);
        }
    }

}
