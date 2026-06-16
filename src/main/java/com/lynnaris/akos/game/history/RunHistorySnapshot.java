package com.lynnaris.akos.game.history;

import java.util.List;
import java.util.Objects;

public record RunHistorySnapshot(List<MatchHistoryEntry> entries) {

    public RunHistorySnapshot {
        Objects.requireNonNull(entries, "entries");
        entries = List.copyOf(entries);
    }
}
