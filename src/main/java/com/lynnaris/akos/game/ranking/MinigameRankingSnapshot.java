package com.lynnaris.akos.game.ranking;

import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record MinigameRankingSnapshot(
    String minigameId,
    List<RankingBucketSnapshot> categories
) {

    public MinigameRankingSnapshot {
        Objects.requireNonNull(categories, "categories");
        categories = List.copyOf(categories);

        if (minigameId == null || minigameId.isBlank()) {
            throw new SessionValidationException("Ranking snapshot minigame id cannot be blank.");
        }

        Set<TeamSizeCategory> configuredCategories = EnumSet.noneOf(TeamSizeCategory.class);

        for (RankingBucketSnapshot category : categories) {
            if (!configuredCategories.add(category.teamSizeCategory())) {
                throw new SessionValidationException(
                    "Duplicate ranking bucket for '" + category.teamSizeCategory().getStorageKey() + "'."
                );
            }
        }

        if (configuredCategories.size() != TeamSizeCategory.values().length) {
            throw new SessionValidationException("Rankings must define buckets for 1p, 2p, 3p, and 4p teams.");
        }
    }
}
