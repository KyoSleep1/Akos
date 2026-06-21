package com.lynnaris.akos.game.util.teleport;

import com.hypixel.hytale.builtin.teleport.TeleportPlugin.WarpComponent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.Reference;
import java.util.logging.Level;

public final class GameTeleportUtil {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private GameTeleportUtil() {
    }

    public static void teleportToWarp(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        WarpComponent warp
    ) {
        if (warp == null || warp.warp() == null) {
            return;
        }

        Teleport teleport = warp.warp().toTeleport();

        if (teleport == null) {
            return;
        }

        store.putComponent(playerRefComponent, Teleport.getComponentType(), teleport);
        playerRef.sendMessage(Message.raw("Warped to " + warp.warp().getId() + "."));
    }

    public static void teleportToWorldSpawn(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        World world = store.getExternalData().getWorld();
        var spawnProvider = world.getWorldConfig().getSpawnProvider();

        if (spawnProvider == null) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Missing spawn provider for world '" + world.getName() + "'.");
            return;
        }

        Transform spawn = spawnProvider.getSpawnPoint(world, playerRef.getUuid());

        if (spawn == null) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Missing spawn point for world '" + world.getName() + "'.");
            return;
        }

        store.putComponent(playerRefComponent, Teleport.getComponentType(), Teleport.createForPlayer(world, spawn));
    }
}
