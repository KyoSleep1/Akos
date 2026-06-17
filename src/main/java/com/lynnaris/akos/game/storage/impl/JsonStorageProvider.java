package com.lynnaris.akos.game.storage.impl;

import com.google.gson.Gson;
import com.lynnaris.akos.game.history.RunHistorySnapshot;
import com.lynnaris.akos.game.ranking.RankingStoreSnapshot;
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
import java.util.List;

public final class JsonStorageProvider implements StorageProvider {

    private final Gson gson = StorageJsonUtil.getOrCreateGson();
    private final Path activeSessionPath;
    private final Path runHistoryPath;
    private final Path rankingsPath;

    public JsonStorageProvider(Path storageDirectory, String activeSessionFile) {
        Objects.requireNonNull(storageDirectory, "storageDirectory");
        Objects.requireNonNull(activeSessionFile, "activeSessionFile");
        this.activeSessionPath = storageDirectory.resolve(activeSessionFile);
        this.runHistoryPath = storageDirectory.resolve("run-history.json");
        this.rankingsPath = storageDirectory.resolve("rankings.json");
    }

    @Override
    public void saveActiveSession(GameSessionSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        writeJson(activeSessionPath, snapshot, "active session");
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
    public void saveRunHistory(RunHistorySnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        writeJson(runHistoryPath, snapshot, "run history");
    }

    @Override
    public RunHistorySnapshot loadRunHistory() {
        if (Files.notExists(runHistoryPath)) {
            return new RunHistorySnapshot(List.of());
        }

        try (Reader reader = Files.newBufferedReader(runHistoryPath, StandardCharsets.UTF_8)) {
            RunHistorySnapshot snapshot = gson.fromJson(reader, RunHistorySnapshot.class);
            return snapshot == null ? new RunHistorySnapshot(List.of()) : snapshot;
        } catch (IOException exception) {
            throw new StorageException("Failed to load run history from " + runHistoryPath + ".", exception);
        }
    }

    @Override
    public void saveRankings(RankingStoreSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        writeJson(rankingsPath, snapshot, "rankings");
    }

    @Override
    public RankingStoreSnapshot loadRankings() {
        if (Files.notExists(rankingsPath)) {
            return new RankingStoreSnapshot(List.of());
        }

        try (Reader reader = Files.newBufferedReader(rankingsPath, StandardCharsets.UTF_8)) {
            RankingStoreSnapshot snapshot = gson.fromJson(reader, RankingStoreSnapshot.class);
            return snapshot == null ? new RankingStoreSnapshot(List.of()) : snapshot;
        } catch (IOException exception) {
            throw new StorageException("Failed to load rankings from " + rankingsPath + ".", exception);
        }
    }

    @Override
    public String describe() {
        return "json:" + activeSessionPath;
    }

    private void writeJson(Path path, Object value, String label) {
        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                gson.toJson(value, writer);
            }
        } catch (IOException exception) {
            throw new StorageException("Failed to save " + label + " to " + path + ".", exception);
        }
    }
}
