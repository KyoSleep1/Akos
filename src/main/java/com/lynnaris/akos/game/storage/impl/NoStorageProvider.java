package com.lynnaris.akos.game.storage.impl;

import com.lynnaris.akos.game.history.RunHistorySnapshot;
import com.lynnaris.akos.game.ranking.RankingStoreSnapshot;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.StorageProvider;
import java.util.List;
import java.util.Optional;

public final class NoStorageProvider implements StorageProvider {

    public static final NoStorageProvider INSTANCE = new NoStorageProvider();

    private NoStorageProvider() {
    }

    @Override
    public void saveActiveSession(GameSessionSnapshot snapshot) {
    }

    @Override
    public Optional<GameSessionSnapshot> loadActiveSession() {
        return Optional.empty();
    }

    @Override
    public void clearActiveSession() {
    }

    @Override
    public void saveRunHistory(RunHistorySnapshot snapshot) {
    }

    @Override
    public RunHistorySnapshot loadRunHistory() {
        return new RunHistorySnapshot(List.of());
    }

    @Override
    public void saveRankings(RankingStoreSnapshot snapshot) {
    }

    @Override
    public RankingStoreSnapshot loadRankings() {
        return new RankingStoreSnapshot(List.of());
    }

    @Override
    public String describe() {
        return "none";
    }
}
