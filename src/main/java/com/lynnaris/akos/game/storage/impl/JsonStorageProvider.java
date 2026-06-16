package com.lynnaris.akos.game.storage.impl;

import com.google.gson.Gson;
import com.lynnaris.akos.game.snapshot.GameSessionSnapshot;
import com.lynnaris.akos.game.storage.StorageException;
import com.lynnaris.akos.game.storage.StorageJsonUtil;
import com.lynnaris.akos.game.storage.StorageProvider;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class JsonStorageProvider implements StorageProvider {

    private final Gson gson = StorageJsonUtil.getOrCreateGson();
    private final Path activeSessionPath;

    public JsonStorageProvider(Path storageDirectory, String activeSessionFile) {
        Objects.requireNonNull(storageDirectory, "storageDirectory");
        Objects.requireNonNull(activeSessionFile, "activeSessionFile");
        this.activeSessionPath = storageDirectory.resolve(activeSessionFile);
    }

    @Override
    public void saveActiveSession(GameSessionSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");

        try {
            Path parent = activeSessionPath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (Writer writer = Files.newBufferedWriter(activeSessionPath, StandardCharsets.UTF_8)) {
                gson.toJson(snapshot, writer);
            }
        } catch (IOException exception) {
            throw new StorageException("Failed to save active session to " + activeSessionPath + ".", exception);
        }
    }

    @Override
    public Optional<GameSessionSnapshot> loadActiveSession() {
        if (Files.notExists(activeSessionPath)) {
            return Optional.empty();
        }

        try (Reader reader = Files.newBufferedReader(activeSessionPath, StandardCharsets.UTF_8)) {
            return Optional.ofNullable(gson.fromJson(reader, GameSessionSnapshot.class));
        } catch (IOException exception) {
            throw new StorageException("Failed to load active session from " + activeSessionPath + ".", exception);
        }
    }

    @Override
    public void clearActiveSession() {
        try {
            Files.deleteIfExists(activeSessionPath);
        } catch (IOException exception) {
            throw new StorageException("Failed to clear active session at " + activeSessionPath + ".", exception);
        }
    }

    @Override
    public String describe() {
        return "json:" + activeSessionPath;
    }
}
