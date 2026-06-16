package com.lynnaris.akos.game.storage;

import com.lynnaris.akos.game.storage.impl.JsonStorageProvider;
import java.nio.file.Path;
import java.util.Objects;

public final class StorageProviderFactory {

    private StorageProviderFactory() {
    }

    public static StorageProvider create(StorageConfig config, Path storageRoot) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(storageRoot, "storageRoot");

        return new JsonStorageProvider(
            storageRoot.resolve(config.json().storageDirectory()),
            config.json().activeSessionFile()
        );
    }
}
