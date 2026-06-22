package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.UseBlockEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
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
        Optional<GameSession> currentSession = InfestedInteractionSupport.findRunningSession();

        if (currentSession.isEmpty()) {
            return;
        }

        GameSession session = currentSession.get();
        InfestedState state = InfestedState.load(session);
        Player player = InfestedInteractionSupport.resolvePlayer(index, chunk, store, event.getContext());

        PlayerRef playerRef = InfestedInteractionSupport.resolvePlayerRef(index, chunk, store, event.getContext());

        if (!InfestedInteractionSupport.isEligiblePlayer(session, player, playerRef)) {
            return;
        }

        World world = store.getExternalData().getWorld();
        
        if (InfestedInteractionSupport.handleSearchTarget(session, state, playerRef, store, event.getTargetBlock())) {
            event.setCancelled(true);
            return;
        }

        if (InfestedInteractionSupport.isVisceralBlock(world, event.getTargetBlock())) {
            event.setCancelled(true);
            InfestedSystem.handleVisceralBlockInteraction(session, state, playerRef, event.getContext());
        }

    }

    @Override
    public Query<EntityStore> getQuery() {
        return Archetype.empty();
    }
}
