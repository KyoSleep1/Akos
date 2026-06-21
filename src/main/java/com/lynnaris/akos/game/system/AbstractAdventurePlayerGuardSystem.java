package com.lynnaris.akos.game.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.CancellableEcsEvent;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameManager;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public abstract class AbstractAdventurePlayerGuardSystem<TEvent extends CancellableEcsEvent>
    extends EntityEventSystem<EntityStore, TEvent> {

    protected AbstractAdventurePlayerGuardSystem(Class<TEvent> eventClass) {
        super(eventClass);
    }

    @Override
    public final void handle(
        int index,
        @NonNullDecl ArchetypeChunk<EntityStore> chunk,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl TEvent event
    ) {
        Ref<EntityStore> entityRef = chunk.getReferenceTo(index);
        Player player = store.getComponent(entityRef, Player.getComponentType());
        PlayerRef playerRef = player == null ? null : store.getComponent(entityRef, PlayerRef.getComponentType());

        if (player == null
            || player.getGameMode() != GameMode.Adventure
            || playerRef == null
            || GameManager.getCurrentSession().isEmpty()
            || GameManager.getCurrentSession().get().findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        event.setCancelled(true);
    }

    @Override
    public final Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }
}
