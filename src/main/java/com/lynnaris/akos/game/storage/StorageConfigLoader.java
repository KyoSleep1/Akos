package com.lynnaris.akos.game.storage;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class StorageConfigLoader {

    private static final Gson GSON = StorageJsonUtil.getOrCreateGson();

    private StorageConfigLoader() {
    }

    public static StorageConfig loadOrCreate(Path configPath) {
        try {
            Path parent = configPath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(configPath)) {
                StorageConfig defaults = StorageConfig.defaults();

                try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
                    GSON.toJson(defaults, writer);
                }

                return defaults;
            }

            try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                StorageConfig config = GSON.fromJson(reader, StorageConfig.class);

                if (config == null) {
                    throw new StorageException("Storage config file is empty: " + configPath);
                }

                return config;
            }
        } catch (IOException exception) {
            throw new StorageException("Failed to load storage config from " + configPath + ".", exception);
        }
    }
}
