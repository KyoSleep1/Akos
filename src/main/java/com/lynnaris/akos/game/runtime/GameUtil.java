package com.lynnaris.akos.game.runtime;

import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.lynnaris.akos.game.player.PlayerSessionState;
import java.util.ArrayList;
import java.util.List;

public final class GameUtil {

    private GameUtil() {
    }

    public static List<PlayerSessionState> collectAdventurePlayers() {
        List<PlayerSessionState> players = new ArrayList<>();

        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            Player player = safePlayer(playerRef);

            if (player == null || player.getGameMode() != GameMode.Adventure) {
                continue;
            }

            players.add(PlayerSessionState.registered(playerRef.getUuid(), playerRef.getUsername()));
        }

        return players;
    }

    private static Player safePlayer(PlayerRef playerRef) {
        try {
            return playerRef.getComponent(Player.getComponentType());
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
