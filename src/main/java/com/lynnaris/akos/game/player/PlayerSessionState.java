package com.lynnaris.akos.game.player;

import com.lynnaris.akos.game.exception.SessionValidationException;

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
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.registered = registered;

        if (playerName == null || playerName.isBlank()) {
            throw new SessionValidationException("Player name cannot be blank.");
        }

        this.playerName = playerName;
    }

    public static PlayerSessionState registered(UUID playerId, String playerName) {
        return new PlayerSessionState(playerId, playerName, true);
    }

    public void putRestoredState(String key, Object value) {
        validateStateKey(key);
        restoredState.put(key, value);
    }

    public void removeRestoredState(String key) {
        validateStateKey(key);
        restoredState.remove(key);
    }

    public void markDisconnected() {
        if (!connected) {
            throw new SessionValidationException("Player '" + playerName + "' is already disconnected.");
        }

        connected = false;
        reconnectEligible = registered && isAlive();
    }

    public void markReconnected() {
        if (connected) {
            throw new SessionValidationException("Player '" + playerName + "' is already connected.");
        }

        if (!canReconnect()) {
            throw new SessionValidationException("Player '" + playerName + "' cannot reconnect in the current state.");
        }

        connected = true;
        reconnectEligible = false;
    }

    public void markDead() {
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

    public boolean isNotRegistered() {
        return !registered;
    }

    public boolean isConnected() {
        return connected;
    }

    public boolean isDisconnected() {
        return !connected;
    }

    public PlayerLifeState getLifeState() {
        return lifeState;
    }

    public boolean isAlive() {
        return lifeState == PlayerLifeState.ALIVE;
    }

    public boolean isDead() {
        return lifeState == PlayerLifeState.DEAD;
    }

    public boolean isReconnectEligible() {
        return reconnectEligible;
    }

    public boolean canReconnect() {
        return registered && isAlive() && isDisconnected() && reconnectEligible;
    }

    public String getProxyEntityId() {
        return proxyEntityId;
    }

    public void setProxyEntityId(String proxyEntityId) {
        this.proxyEntityId = proxyEntityId;
    }

    public Map<String, Object> getRestoredState() {
        return Collections.unmodifiableMap(restoredState);
    }
}
