package com.lynnaris.akos.game.history;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class MatchHistoryStore {

    private final Map<UUID, MatchHistoryEntry> entriesBySessionId = new LinkedHashMap<>();

    private MatchHistoryStore() {
    }

    public static MatchHistoryStore empty() {
        return new MatchHistoryStore();
    }

    public static MatchHistoryStore restore(RunHistorySnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");

        MatchHistoryStore store = empty();

        for (MatchHistoryEntry entry : snapshot.entries()) {
            store.record(entry);
        }

        return store;
    }

    public void record(MatchHistoryEntry entry) {
        Objects.requireNonNull(entry, "entry");
        entriesBySessionId.put(entry.sessionId(), entry);
    }

    public List<MatchHistoryEntry> getAll() {
        return entriesBySessionId.values().stream()
            .sorted(Comparator.comparing(MatchHistoryEntry::recordedAt).reversed())
            .toList();
    }

    public List<MatchHistoryEntry> getByMinigame(String minigameId) {
        return getAll().stream()
            .filter(entry -> entry.minigameId().equals(minigameId))
            .toList();
    }

    public boolean containsSession(UUID sessionId) {
        return entriesBySessionId.containsKey(sessionId);
    }

    public RunHistorySnapshot snapshot() {
        return new RunHistorySnapshot(List.copyOf(entriesBySessionId.values()));
    }

    public int size() {
        return entriesBySessionId.size();
    }

    public Collection<MatchHistoryEntry> entries() {
        return List.copyOf(entriesBySessionId.values());
    }
}
