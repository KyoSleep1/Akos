package com.lynnaris.akos.game.player;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.snapshot.PlayerSessionSnapshot;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class PlayerSessionState {

    private final UUID playerId;
    private final String playerName;
    private final boolean registered;
    private final Map<String, Object> restoredState = new LinkedHashMap<>();

    private boolean connected = true;
    private boolean reconnectEligible;
    private PlayerLifeState lifeState = PlayerLifeState.ALIVE;
    private String proxyEntityId;

    public PlayerSessionState(UUID playerId, String playerName, boolean registered) {
        this(playerId, playerName, registered, true, false, PlayerLifeState.ALIVE, null, Map.of());
    }

    private PlayerSessionState(
        UUID playerId,
        String playerName,
        boolean registered,
        boolean connected,
        boolean reconnectEligible,
        PlayerLifeState lifeState,
        String proxyEntityId,
        Map<String, Object> restoredState
    ) {
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.registered = registered;
        this.connected = connected;
        this.reconnectEligible = reconnectEligible;
        this.lifeState = Objects.requireNonNull(lifeState, "lifeState");
        this.proxyEntityId = proxyEntityId;

        if (playerName == null || playerName.isBlank()) {
            throw new SessionValidationException("Player name cannot be blank.");
        }

        this.playerName = playerName;
        this.restoredState.putAll(copyRestoredState(restoredState));

        if (connected && reconnectEligible) {
            throw new SessionValidationException(
                "Player '" + playerName + "' cannot be connected and reconnect-eligible at the same time."
            );
        }

        if (!registered && reconnectEligible) {
            throw new SessionValidationException(
                "Unregistered player '" + playerName + "' cannot be reconnect-eligible."
            );
        }

        if (lifeState == PlayerLifeState.DEAD && reconnectEligible) {
            throw new SessionValidationException(
                "Dead player '" + playerName + "' cannot be reconnect-eligible."
            );
        }
    }

    public static PlayerSessionState registered(UUID playerId, String playerName) {
        return new PlayerSessionState(playerId, playerName, true);
    }

    public static PlayerSessionState restore(PlayerSessionSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new PlayerSessionState(
            snapshot.playerId(),
            snapshot.playerName(),
            snapshot.registered(),
            snapshot.connected(),
            snapshot.reconnectEligible(),
            snapshot.lifeState(),
            snapshot.proxyEntityId(),
            snapshot.restoredState()
        );
    }

    public synchronized void putRestoredState(String key, Object value) {
        validateStateKey(key);
        restoredState.put(key, value);
    }

    public synchronized void removeRestoredState(String key) {
        validateStateKey(key);
        restoredState.remove(key);
    }

    public synchronized void markDisconnected() {
        if (!connected) {
            throw new SessionValidationException("Player '" + playerName + "' is already disconnected.");
        }

        connected = false;
        reconnectEligible = registered && isAlive();
    }

    public synchronized void markReconnected() {
        if (connected) {
            throw new SessionValidationException("Player '" + playerName + "' is already connected.");
        }

        if (!canReconnect()) {
            throw new SessionValidationException("Player '" + playerName + "' cannot reconnect in the current state.");
        }

        connected = true;
        reconnectEligible = false;
    }

    public synchronized void markDead() {
        if (isDead()) {
            return;
        }

        lifeState = PlayerLifeState.DEAD;
        reconnectEligible = false;
    }

    private void validateStateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new SessionValidationException("Restored state key cannot be blank.");
        }
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public synchronized boolean isRegistered() {
        return registered;
    }

    public synchronized boolean isNotRegistered() {
        return !registered;
    }

    public synchronized boolean isConnected() {
        return connected;
    }

    public synchronized boolean isDisconnected() {
        return !connected;
    }

    public synchronized PlayerLifeState getLifeState() {
        return lifeState;
    }

    public synchronized boolean isAlive() {
        return lifeState == PlayerLifeState.ALIVE;
    }

    public synchronized boolean isDead() {
        return lifeState == PlayerLifeState.DEAD;
    }

    public synchronized boolean isReconnectEligible() {
        return reconnectEligible;
    }

    public synchronized boolean canReconnect() {
        return registered && isAlive() && isDisconnected() && reconnectEligible;
    }

    public synchronized String getProxyEntityId() {
        return proxyEntityId;
    }

    public synchronized void setProxyEntityId(String proxyEntityId) {
        this.proxyEntityId = proxyEntityId;
    }

    public synchronized Map<String, Object> getRestoredState() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(restoredState));
    }

    public synchronized PlayerSessionSnapshot snapshot() {
        return new PlayerSessionSnapshot(
            playerId,
            playerName,
            registered,
            connected,
            reconnectEligible,
            lifeState,
            proxyEntityId,
            restoredState
        );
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

        return copiedState;
    }
}
