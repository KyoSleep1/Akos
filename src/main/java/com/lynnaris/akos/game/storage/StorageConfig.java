package com.lynnaris.akos.game.storage;

import java.util.Objects;

public record StorageConfig(JsonStorageConfig json) {

    public StorageConfig {
        Objects.requireNonNull(json, "json");
    }

    public static StorageConfig defaults() {
        return new StorageConfig(JsonStorageConfig.defaults());
    }
}
