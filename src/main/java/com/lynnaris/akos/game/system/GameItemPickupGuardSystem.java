package com.lynnaris.akos.game.system;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.InteractivelyPickupItemEvent;
import com.hypixel.hytale.server.core.modules.entity.item.PickupItemComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameManager;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class GameItemPickupGuardSystem extends EntityEventSystem<EntityStore, InteractivelyPickupItemEvent> {

    public GameItemPickupGuardSystem() {
        super(InteractivelyPickupItemEvent.class);
    }

    @Override
    public void handle(
        int index,
        @NonNullDecl ArchetypeChunk<EntityStore> chunk,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl InteractivelyPickupItemEvent event
    ) {
        Ref<EntityStore> itemRef = chunk.getReferenceTo(index);
        PickupItemComponent pickupItem = store.getComponent(itemRef, PickupItemComponent.getComponentType());

        if (pickupItem == null) {
            return;
        }

        Ref<EntityStore> targetRef = pickupItem.getTargetRef();

        if (targetRef == null) {
            return;
        }

        Player player = store.getComponent(targetRef, Player.getComponentType());
        PlayerRef playerRef = player == null ? null : store.getComponent(targetRef, PlayerRef.getComponentType());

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
    public Query<EntityStore> getQuery() {
        return Archetype.of(PickupItemComponent.getComponentType());
    }
}
