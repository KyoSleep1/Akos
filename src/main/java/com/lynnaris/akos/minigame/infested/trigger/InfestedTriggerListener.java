package com.lynnaris.akos.minigame.infested.trigger;

import com.hypixel.hytale.builtin.triggervolumes.effect.TriggerEventType;
import com.hypixel.hytale.builtin.triggervolumes.event.TriggerVolumeEvent;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import java.util.Objects;

public final class InfestedTriggerListener {

    private InfestedTriggerListener() {
    }

    public static void init(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getEventRegistry().registerGlobal(TriggerVolumeEvent.class, InfestedTriggerListener::onTriggerVolume);
    }

    private static void onTriggerVolume(TriggerVolumeEvent event) {
        if (event == null || !isInfestedTrigger(event.getVolumeId())) {
            return;
        }

        PlayerRef playerRef = Universe.get().getPlayer(event.getEntityUuid());

        if (playerRef == null || !playerRef.isValid()) {
            return;
        }

        if (!isAdventurePlayer(playerRef)) {
            return;
        }

        if (event.getTriggerEventType() == TriggerEventType.ENTER) {
            InfestedTriggerApi.enter(event.getVolumeId(), playerRef);
            return;
        }

        if (event.getTriggerEventType() == TriggerEventType.EXIT) {
            InfestedTriggerApi.leave(event.getVolumeId(), playerRef);
        }
    }

    private static boolean isInfestedTrigger(String triggerId) {
        return InfestedArena.START_QUEUE_TRIGGER_ID.equals(triggerId)
            || InfestedArena.ZONE_TWO_TRIGGER_ID.equals(triggerId)
            || InfestedArena.FINAL_TRIGGER_ID.equals(triggerId);
    }

    private static boolean isAdventurePlayer(PlayerRef playerRef) {
        var playerRefComponent = playerRef.getReference();

        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return false;
        }

        Store<EntityStore> store = playerRefComponent.getStore();
        Player player = store.getComponent(playerRefComponent, Player.getComponentType());
        return player != null && player.getGameMode() == GameMode.Adventure;
    }
}
