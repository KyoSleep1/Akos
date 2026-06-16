package com.lynnaris.akos.game.storage;

import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.impl.NoStorageProvider;
import java.util.Optional;

public interface StorageProvider {

    void saveActiveSession(GameSessionSnapshot snapshot);

    Optional<GameSessionSnapshot> loadActiveSession();

    void clearActiveSession();

    default String describe() {
        return getClass().getSimpleName();
    }

    static StorageProvider noStorage() {
        return NoStorageProvider.INSTANCE;
    }
}
