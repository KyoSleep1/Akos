package com.lynnaris.akos.game.team;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.snapshot.TeamSessionSnapshot;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class TeamSession {

    public static final int MIN_PLAYERS = 1;
    public static final int MAX_PLAYERS = 4;

    private final UUID teamId;
    private final Map<UUID, PlayerSessionState> players;

    public TeamSession(Collection<PlayerSessionState> players) {
        this(UUID.randomUUID(), players);
    }

    public TeamSession(UUID teamId, Collection<PlayerSessionState> players) {
        this.teamId = Objects.requireNonNull(teamId, "teamId");
        Objects.requireNonNull(players, "players");

        if (players.isEmpty() || players.size() > MAX_PLAYERS) {
            throw new SessionValidationException(
                "Team size must be between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " players."
            );
        }

        Map<UUID, PlayerSessionState> playersById = new LinkedHashMap<>();

        for (PlayerSessionState player : players) {
            if (player == null) {
                throw new SessionValidationException("Team players cannot contain null entries.");
            }

            if (player.isNotRegistered()) {
                throw new SessionValidationException(
                    "Player '" + player.getPlayerName() + "' must be registered before joining a team session."
                );
            }

            PlayerSessionState previous = playersById.putIfAbsent(player.getPlayerId(), player);

            if (previous != null) {
                throw new SessionValidationException(
                    "Player '" + player.getPlayerName() + "' is duplicated in the same team session."
                );
            }
        }

        this.players = Collections.unmodifiableMap(playersById);
    }

    public UUID getTeamId() {
        return teamId;
    }

    public Collection<PlayerSessionState> getPlayers() {
        return players.values();
    }

    public int size() {
        return players.size();
    }

    public TeamSizeCategory getTeamSizeCategory() {
        return TeamSizeCategory.fromPlayerCount(size());
    }

    public boolean containsPlayer(UUID playerId) {
        return players.containsKey(playerId);
    }

    public Optional<PlayerSessionState> findPlayer(UUID playerId) {
        return Optional.ofNullable(players.get(playerId));
    }

    public PlayerSessionState requirePlayer(UUID playerId) {
        PlayerSessionState playerState = players.get(playerId);

        if (playerState == null) {
            throw new SessionValidationException("Player '" + playerId + "' is not registered for this team.");
        }

        return playerState;
    }

    public TeamSessionSnapshot snapshot() {
        return new TeamSessionSnapshot(
            teamId,
            players.values().stream()
                .map(PlayerSessionState::snapshot)
                .toList()
        );
    }

    public static TeamSession restore(TeamSessionSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        return new TeamSession(
            snapshot.teamId(),
            snapshot.players().stream()
                .map(PlayerSessionState::restore)
                .toList()
        );
    }
}
