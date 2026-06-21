package com.lynnaris.akos.game.util.world;

import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.lynnaris.akos.game.exception.SessionValidationException;
import java.util.Optional;
import java.util.UUID;

public final class GameWorldUtil {

    private GameWorldUtil() {
    }

    public static World requireWorld(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            throw new SessionValidationException("World name is required.");
        }

        World world = Universe.get().getWorld(worldName);

        if (world == null) {
            throw new SessionValidationException("World '" + worldName + "' is required.");
        }

        return world;
    }

    public static Optional<World> findWorld(UUID worldId) {
        if (worldId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(Universe.get().getWorld(worldId));
    }
}
