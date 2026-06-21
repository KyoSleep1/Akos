package com.lynnaris.akos.minigame.visceral.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.minigame.visceral.VisceralKeyMinigame;
import com.lynnaris.akos.minigame.visceral.state.BodyState;
import com.lynnaris.akos.minigame.visceral.state.VisceralKeyState;
import java.util.Optional;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class VisceralKeyBreakBlockSystem extends EntityEventSystem<EntityStore, BreakBlockEvent> {

    public VisceralKeyBreakBlockSystem() {
        super(BreakBlockEvent.class);
    }

    @Override
    public void handle(
        int index,
        @NonNullDecl ArchetypeChunk<EntityStore> chunk,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl BreakBlockEvent event
    ) {
        Optional<GameSession> currentSession = GameManager.getCurrentSession();

        if (currentSession.isEmpty()
            || GameManager.getCurrentState() != GameLifecycleState.RUNNING
            || !VisceralKeyMinigame.ID.equals(currentSession.get().getMinigameId())) {
            return;
        }

        GameSession session = currentSession.get();
        VisceralKeyState state = VisceralKeyState.load(session);
        PlayerRef playerRef = resolvePlayer(index, chunk, store);

        if (playerRef == null || session.findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        Optional<BodyState> bodyState = state.findBodyAt(event.getTargetBlock());

        if (bodyState.isEmpty()) {
            return;
        }

        event.setCancelled(true);
        VisceralKeySystem.handleBodyInteraction(session, state, bodyState.get(), playerRef, store, false);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }

    private PlayerRef resolvePlayer(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store
    ) {
        Ref<EntityStore> entityRef = chunk.getReferenceTo(index);
        Player player = store.getComponent(entityRef, Player.getComponentType());
        return player == null ? null : store.getComponent(entityRef, PlayerRef.getComponentType());
    }
}
