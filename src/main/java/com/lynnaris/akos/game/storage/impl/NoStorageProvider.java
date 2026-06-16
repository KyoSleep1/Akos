package com.lynnaris.akos.game.storage.impl;

import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.StorageProvider;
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
    public String describe() {
        return "none";
    }
}
