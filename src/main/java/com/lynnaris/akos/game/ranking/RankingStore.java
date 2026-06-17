package com.lynnaris.akos.game.ranking;

import com.lynnaris.akos.game.team.TeamSizeCategory;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class RankingStore {

    private final Map<String, EnumMap<TeamSizeCategory, List<RankingEntry>>> entriesByMinigame = new LinkedHashMap<>();

    private RankingStore() {
    }

    public static RankingStore empty() {
        return new RankingStore();
    }

    public static RankingStore restore(RankingStoreSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");

        RankingStore store = empty();

        for (MinigameRankingSnapshot minigame : snapshot.minigames()) {
            for (RankingBucketSnapshot bucket : minigame.categories()) {
                for (RankingEntry entry : bucket.entries()) {
                    store.record(entry);
                }
            }
        }

        return store;
    }

    public void record(RankingEntry entry) {
        Objects.requireNonNull(entry, "entry");
        List<RankingEntry> bucket = bucket(entry.minigameId(), entry.teamSizeCategory());
        bucket.removeIf(existing -> existing.sessionId().equals(entry.sessionId()));
        bucket.add(entry);
        bucket.sort(
            java.util.Comparator.comparing(RankingEntry::activeGameplayTime)
                .thenComparing(RankingEntry::recordedAt)
        );
    }

    public List<RankingEntry> getEntries(String minigameId, TeamSizeCategory teamSizeCategory) {
        Objects.requireNonNull(teamSizeCategory, "teamSizeCategory");
        return List.copyOf(bucket(minigameId, teamSizeCategory));
    }

    public MinigameRankingSnapshot getMinigameRanking(String minigameId) {
        return new MinigameRankingSnapshot(minigameId, bucketsFor(minigameId));
    }

    public RankingStoreSnapshot snapshot() {
        return new RankingStoreSnapshot(entriesByMinigame.keySet().stream()
            .map(this::getMinigameRanking)
            .toList());
    }

    private List<RankingBucketSnapshot> bucketsFor(String minigameId) {
        List<RankingBucketSnapshot> buckets = new ArrayList<>();

        for (TeamSizeCategory category : TeamSizeCategory.values()) {
            buckets.add(new RankingBucketSnapshot(category, getEntries(minigameId, category)));
        }

        return buckets;
    }

    private List<RankingEntry> bucket(String minigameId, TeamSizeCategory teamSizeCategory) {
        if (minigameId == null || minigameId.isBlank()) {
            throw new com.lynnaris.akos.game.exception.SessionValidationException("Ranking minigame id cannot be blank.");
        }

        return entriesByMinigame
            .computeIfAbsent(minigameId, ignored -> createEmptyBuckets())
            .computeIfAbsent(teamSizeCategory, ignored -> new ArrayList<>());
    }

    private EnumMap<TeamSizeCategory, List<RankingEntry>> createEmptyBuckets() {
        EnumMap<TeamSizeCategory, List<RankingEntry>> buckets = new EnumMap<>(TeamSizeCategory.class);

        for (TeamSizeCategory category : TeamSizeCategory.values()) {
            buckets.put(category, new ArrayList<>());
        }

        return buckets;
    }
}
