package com.lynnaris.akos.game.ranking;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.util.List;
import java.util.Objects;

public record RankingBucketSnapshot(
    TeamSizeCategory teamSizeCategory,
    List<RankingEntry> entries
) {

    public RankingBucketSnapshot {
        Objects.requireNonNull(teamSizeCategory, "teamSizeCategory");
        Objects.requireNonNull(entries, "entries");
        entries = List.copyOf(entries);

        for (RankingEntry entry : entries) {
            if (entry.teamSizeCategory() != teamSizeCategory) {
                throw new SessionValidationException(
                    "Ranking bucket '" + teamSizeCategory.getStorageKey() + "' contains an entry for '"
                        + entry.teamSizeCategory().getStorageKey() + "'."
                );
            }
        }
    }
}
