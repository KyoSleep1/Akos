package com.lynnaris.akos.game.storage;

import com.lynnaris.akos.Reference;
import java.nio.file.Path;

public final class StorageManager {

    private static final Path STORAGE_ROOT = Path.of(Reference.ID);
    private static final Path STORAGE_CONFIG_PATH = STORAGE_ROOT.resolve("storage-config.json");
    private static StorageProvider provider = StorageProvider.noStorage();

    private StorageManager() {
    }

    public static void init() {
        StorageConfig storageConfig = StorageConfigLoader.loadOrCreate(STORAGE_CONFIG_PATH);
        provider = StorageProviderFactory.create(storageConfig, STORAGE_ROOT);
    }

    public static void shutdown() {
        provider = StorageProvider.noStorage();
    }

    public static StorageProvider getProvider() {
        return provider;
    }

    public static String describeProvider() {
        return provider.describe();
    }
}
