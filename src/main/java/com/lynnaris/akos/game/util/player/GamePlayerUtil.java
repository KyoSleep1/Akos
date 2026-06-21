package com.lynnaris.akos.game.util.player;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;
import java.util.UUID;

public final class GamePlayerUtil {

    private GamePlayerUtil() {
    }

    public static void forRegisteredPlayer(GameSession session, PlayerWorldAction action) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef != null) {
                forPlayer(playerRef, action);
            }
        }
    }

    public static void forPlayer(PlayerRef playerRef, PlayerWorldAction action) {
        UUID worldId = playerRef.getWorldUuid();

        if (worldId == null) {
            return;
        }

        World world = Universe.get().getWorld(worldId);

        if (world == null) {
            return;
        }

        world.execute(() -> {
            Ref<EntityStore> playerRefComponent = playerRef.getReference();

            if (playerRefComponent == null || !playerRefComponent.isValid()) {
                return;
            }

            action.accept(playerRef, playerRefComponent.getStore(), playerRefComponent);
        });
    }

    public static void sendToRegisteredPlayers(GameSession session, String message) {
        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            PlayerRef playerRef = Universe.get().getPlayer(playerState.getPlayerId());

            if (playerRef != null) {
                playerRef.sendMessage(Message.raw(message));
            }
        }
    }

    public static void showTitle(PlayerRef playerRef, String title, String subtitle) {
        EventTitleUtil.showEventTitleToPlayer(playerRef, Message.raw(title), Message.raw(subtitle), false);
    }

    @FunctionalInterface
    public interface PlayerWorldAction {
        void accept(PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> playerRefComponent);
    }
}
