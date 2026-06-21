package com.lynnaris.akos.game.util;

import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.lynnaris.akos.game.player.PlayerSessionState;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class GameUtil {

    private GameUtil() {
    }

    public static List<PlayerSessionState> collectAdventurePlayers() {
        Map<UUID, PlayerSessionState> players = new LinkedHashMap<>();

        for (var world : Universe.get().getWorlds().values()) {
            for (PlayerRef playerRef : world.getPlayerRefs()) {
                Entity entity = world.getEntity(playerRef.getUuid());

                if (!(entity instanceof Player player) || player.getGameMode() != GameMode.Adventure) {
                    continue;
                }

                players.putIfAbsent(
                    playerRef.getUuid(),
                    PlayerSessionState.registered(playerRef.getUuid(), playerRef.getUsername())
                );
            }
        }

        return List.copyOf(players.values());
    }
}
