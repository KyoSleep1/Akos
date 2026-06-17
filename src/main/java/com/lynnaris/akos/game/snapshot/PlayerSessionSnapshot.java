package com.lynnaris.akos.game.snapshot;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerEliminationCause;
import com.lynnaris.akos.game.player.PlayerLifeState;
import com.lynnaris.akos.game.player.PlayerRecoveryState;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record PlayerSessionSnapshot(
    UUID playerId,
    String playerName,
    boolean registered,
    boolean connected,
    boolean reconnectEligible,
    PlayerLifeState lifeState,
    PlayerEliminationCause eliminationCause,
    String proxyEntityId,
    PlayerRecoveryState recoveryState,
    Map<String, Object> restoredState
) {

  public PlayerSessionSnapshot {
    Objects.requireNonNull(playerId, "playerId");
    Objects.requireNonNull(lifeState, "lifeState");
    eliminationCause = eliminationCause == null ? PlayerEliminationCause.NONE : eliminationCause;
    restoredState = copyRestoredState(restoredState);

    if (playerName == null || playerName.isBlank()) {
      throw new SessionValidationException("Player name cannot be blank.");
    }
  }

  private static Map<String, Object> copyRestoredState(Map<String, Object> restoredState) {
    Objects.requireNonNull(restoredState, "restoredState");

    Map<String, Object> copiedState = new LinkedHashMap<>();

    for (Map.Entry<String, Object> entry : restoredState.entrySet()) {
      String key = entry.getKey();

      if (key == null || key.isBlank()) {
        throw new SessionValidationException("Restored state key cannot be blank.");
      }

      copiedState.put(key, entry.getValue());
    }

    return Collections.unmodifiableMap(copiedState);
  }
}
