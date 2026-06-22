package com.lynnaris.akos.minigame.infested;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.system.PlayerDeathSessionSyncSystem;
import com.lynnaris.akos.minigame.infested.system.InfestedDamageBlockSystem;
import com.lynnaris.akos.minigame.infested.system.InfestedUseBlockSystem;
import com.lynnaris.akos.minigame.infested.trigger.InfestedTriggerListener;
import java.util.Objects;

public final class InfestedRegistry {

    private InfestedRegistry() {
    }

    public static void registerSystems(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        InfestedTriggerListener.init(plugin);
        InfestedInteractionListener.init(plugin);
        plugin.getEntityStoreRegistry().registerSystem(new InfestedDamageBlockSystem());
        plugin.getEntityStoreRegistry().registerSystem(new InfestedUseBlockSystem());
        plugin.getEntityStoreRegistry().registerSystem(new PlayerDeathSessionSyncSystem());
    }
}
