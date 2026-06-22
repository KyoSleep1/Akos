package com.lynnaris.akos.listener;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerSetupConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerRecoveryState;
import com.lynnaris.akos.game.util.player.GamePlayerUtil;
import com.lynnaris.akos.minigame.infested.hud.InfestedObjectiveHudService;
import java.time.Instant;
import java.util.Objects;
import java.util.logging.Level;

public final class PlayerSessionListener {

  private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
  private static final String PLAYER_MODEL_ASSET_ID = "Robot";

  private PlayerSessionListener() {
  }

  public static void init(AkosPlugin plugin) {
    Objects.requireNonNull(plugin, "plugin");

    plugin.getEventRegistry()
        .register(PlayerSetupConnectEvent.class, PlayerSessionListener::onPlayerSetupConnect);
    plugin.getEventRegistry()
        .register(PlayerConnectEvent.class, PlayerSessionListener::onPlayerConnect);
    plugin.getEventRegistry()
        .registerGlobal(PlayerReadyEvent.class, PlayerSessionListener::onPlayerReady);
    plugin.getEventRegistry()
        .register(PlayerDisconnectEvent.class, PlayerSessionListener::onPlayerDisconnect);
  }

  private static void onPlayerSetupConnect(PlayerSetupConnectEvent event) {
    GameManager.getJoinRejectionReason(event.getUuid()).ifPresent(reason -> {
      event.setCancelled(true);
      event.setReason(Message.raw(reason));
    });
  }

  private static void onPlayerConnect(PlayerConnectEvent event) {
    GameManager.handlePlayerConnect(event.getPlayerRef().getUuid());
  }

  private static void onPlayerReady(PlayerReadyEvent event) {
    if (!event.getPlayerRef().isValid()) {
      return;
    }

    try {
      GamePlayerUtil.setPlayerModel(
          event.getPlayerRef().getStore(),
          event.getPlayerRef(),
          PLAYER_MODEL_ASSET_ID
      );
    } catch (SessionValidationException exception) {
      LOGGER.at(Level.WARNING).log(
          "AKOS could not apply player model '" + PLAYER_MODEL_ASSET_ID + "'. Continuing without it.",
          exception
      );
    }

    InfestedObjectiveHudService.showLobbyHud(event.getPlayerRef().getStore(), event.getPlayerRef());
  }

  private static void onPlayerDisconnect(PlayerDisconnectEvent event) {
    PlayerRef playerRef = event.getPlayerRef();
    final String disconnectReason = event.getDisconnectReason().toString();
    GameManager.handlePlayerDisconnect(playerRef.getUuid(),
        captureRecoveryState(playerRef, disconnectReason));
  }

  private static PlayerRecoveryState captureRecoveryState(PlayerRef playerRef,
      String disconnectReason) {
    Transform transform = playerRef.getTransform();
    Rotation3f bodyRotation = new Rotation3f(transform.getRotation());
    Rotation3f headRotation = new Rotation3f(playerRef.getHeadRotation());

    return new PlayerRecoveryState(
        Instant.now(),
        playerRef.getWorldUuid(),
        transform.getPosition().x(),
        transform.getPosition().y(),
        transform.getPosition().z(),
        bodyRotation.pitch(),
        bodyRotation.yaw(),
        bodyRotation.roll(),
        headRotation.pitch(),
        headRotation.yaw(),
        headRotation.roll(),
        disconnectReason
    );
  }
}
