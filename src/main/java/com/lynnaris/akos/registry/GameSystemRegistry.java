package com.lynnaris.akos.registry;

import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.system.GameBlockBreakGuardSystem;
import com.lynnaris.akos.game.system.GameBlockPlaceGuardSystem;
import com.lynnaris.akos.game.system.GameItemDropGuardSystem;
import com.lynnaris.akos.game.system.GameItemPickupGuardSystem;
import java.util.Objects;

public final class GameSystemRegistry {

    private GameSystemRegistry() {
    }

    public static void init(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getEntityStoreRegistry().registerSystem(new GameBlockBreakGuardSystem());
        plugin.getEntityStoreRegistry().registerSystem(new GameBlockPlaceGuardSystem());
        plugin.getEntityStoreRegistry().registerSystem(new GameItemDropGuardSystem());
        plugin.getEntityStoreRegistry().registerSystem(new GameItemPickupGuardSystem());
    }
}
