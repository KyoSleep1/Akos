package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.UseBlockEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.minigame.infested.InfestedMinigame;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import com.lynnaris.akos.minigame.infested.state.BodyState;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.state.SearchableContainerState;
import java.util.Optional;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class InfestedUseBlockSystem extends EntityEventSystem<EntityStore, UseBlockEvent.Pre> {

    public InfestedUseBlockSystem() {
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
            || !InfestedMinigame.ID.equals(currentSession.get().getMinigameId())) {
            return;
        }

        GameSession session = currentSession.get();
        InfestedState state = InfestedState.load(session);
        PlayerRef playerRef = resolvePlayer(index, chunk, store, event.getContext());

        if (playerRef == null || session.findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        Optional<SearchableContainerState> containerState = state.findContainerAt(event.getTargetBlock());

        if (containerState.isPresent()) {
            event.setCancelled(true);
            InfestedSystem.handleContainerInteraction(session, state, containerState.get(), playerRef, store);
            return;
        }

        if (GameBlockUtil.matches(InfestedArena.ACCESS_DOOR_POSITION, event.getTargetBlock())) {
            event.setCancelled(true);
            InfestedSystem.handleAccessDoorInteraction(session, state, playerRef, event.getContext());
            return;
        }

        Optional<BodyState> bodyState = state.findBodyAt(event.getTargetBlock());

        if (bodyState.isPresent()) {
            event.setCancelled(true);
            InfestedSystem.handleBodyInteraction(session, state, bodyState.get(), playerRef, store);
            return;
        }

        if (GameBlockUtil.matches(InfestedArena.VISCERAL_DOOR_POSITION, event.getTargetBlock())) {
            event.setCancelled(true);
            InfestedSystem.handleVisceralDoorInteraction(session, state, playerRef, event.getContext());
        }
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Archetype.empty();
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
}
