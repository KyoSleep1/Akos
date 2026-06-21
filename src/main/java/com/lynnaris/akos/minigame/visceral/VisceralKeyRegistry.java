package com.lynnaris.akos.minigame.visceral;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.system.PlayerDeathSessionSyncSystem;
import com.lynnaris.akos.minigame.visceral.system.VisceralKeyBreakBlockSystem;
import com.lynnaris.akos.minigame.visceral.system.VisceralKeyUseBlockSystem;
import java.util.Objects;

public final class VisceralKeyRegistry {

    private VisceralKeyRegistry() {
    }

    public static void registerSystems(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyBreakBlockSystem());
        plugin.getEntityStoreRegistry().registerSystem(new VisceralKeyUseBlockSystem());
        plugin.getEntityStoreRegistry().registerSystem(new PlayerDeathSessionSyncSystem());
    }
}
