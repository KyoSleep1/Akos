package com.lynnaris.akos.game.ranking;

import java.util.List;
import java.util.Objects;

public record RankingStoreSnapshot(List<MinigameRankingSnapshot> minigames) {

    public RankingStoreSnapshot {
        Objects.requireNonNull(minigames, "minigames");
        minigames = List.copyOf(minigames);
    }
}
