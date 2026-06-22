package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import java.util.Optional;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class InfestedDamageBlockSystem extends EntityEventSystem<EntityStore, DamageBlockEvent> {

    public InfestedDamageBlockSystem() {
        super(DamageBlockEvent.class);
    }

    @Override
    public void handle(
        int index,
        @NonNullDecl ArchetypeChunk<EntityStore> chunk,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl DamageBlockEvent event
    ) {
        if (event.getTargetBlock() == null) {
            return;
        }

        Optional<GameSession> currentSession = InfestedInteractionSupport.findRunningSession();

        if (currentSession.isEmpty()) {
            return;
        }

        GameSession session = currentSession.get();
        Player player = InfestedInteractionSupport.resolvePlayer(index, chunk, store, null);
        PlayerRef playerRef = InfestedInteractionSupport.resolvePlayerRef(index, chunk, store, null);
        Ref<EntityStore> playerRefComponent = chunk.getReferenceTo(index);

        if (!InfestedInteractionSupport.isEligiblePlayer(session, player, playerRef)) {
            return;
        }

        InfestedState state = InfestedState.load(session);

        if (InfestedInteractionSupport.handleSearchTarget(session, state, playerRef, store, event.getTargetBlock())) {
            event.setCancelled(true);
            event.setDamage(0.0F);
            return;
        }

        World world = store.getExternalData().getWorld();

        if (!InfestedInteractionSupport.isVisceralBlock(world, event.getTargetBlock())) {
            return;
        }

        event.setCancelled(true);
        event.setDamage(0.0F);
        InfestedSystem.handleVisceralBlockPunchInteraction(session, state, playerRef, store, playerRefComponent);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Archetype.empty();
    }
}
