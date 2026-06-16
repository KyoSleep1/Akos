package com.lynnaris.akos.game.snapshot;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.team.TeamSession;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record TeamSessionSnapshot(UUID teamId, List<PlayerSessionSnapshot> players) {

  public TeamSessionSnapshot {
    Objects.requireNonNull(teamId, "teamId");
    players = List.copyOf(players);

    if (players.isEmpty() || players.size() > TeamSession.MAX_PLAYERS) {
      throw new SessionValidationException(
          "Team size must be between " + TeamSession.MIN_PLAYERS + " and " + TeamSession.MAX_PLAYERS + " players."
      );
    }
  }
}
