package com.lynnaris.akos.game.storage;

import com.lynnaris.akos.game.history.RunHistorySnapshot;
import com.lynnaris.akos.game.ranking.RankingStoreSnapshot;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.impl.NoStorageProvider;
import java.util.Optional;

public interface StorageProvider {

    void saveActiveSession(GameSessionSnapshot snapshot);

    Optional<GameSessionSnapshot> loadActiveSession();

    void clearActiveSession();

    void saveRunHistory(RunHistorySnapshot snapshot);

    RunHistorySnapshot loadRunHistory();

    void saveRankings(RankingStoreSnapshot snapshot);

    RankingStoreSnapshot loadRankings();

    default String describe() {
        return getClass().getSimpleName();
    }

    static StorageProvider noStorage() {
        return NoStorageProvider.INSTANCE;
    }
}
