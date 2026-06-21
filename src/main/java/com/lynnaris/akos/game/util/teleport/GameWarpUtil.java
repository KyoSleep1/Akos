package com.lynnaris.akos.game.util.teleport;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin;
import com.hypixel.hytale.builtin.teleport.TeleportPlugin.WarpComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.util.world.GameWorldUtil;
import java.util.Locale;

public final class GameWarpUtil {

    private GameWarpUtil() {
    }

    public static WarpComponent requireWarp(String warpId) {
        TeleportPlugin teleportPlugin = TeleportPlugin.get();

        if (!teleportPlugin.isWarpsLoaded()) {
            teleportPlugin.loadWarps();
        }

        var warp = teleportPlugin.getWarps().get(warpId.toLowerCase(Locale.ROOT));

        if (warp == null) {
            throw new SessionValidationException("Warp '" + warpId + "' is required.");
        }

        return new WarpComponent(warp);
    }

    public static World requireWarpWorld(WarpComponent warp) {
        if (warp == null || warp.warp() == null) {
            throw new SessionValidationException("Warp is required.");
        }

        return GameWorldUtil.requireWorld(warp.warp().getWorld());
    }
}
