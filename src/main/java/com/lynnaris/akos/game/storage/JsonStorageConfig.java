package com.lynnaris.akos.game.storage;

import java.util.Objects;

public record JsonStorageConfig(
    String storageDirectory,
    String activeSessionFile
) {

    public JsonStorageConfig {
        Objects.requireNonNull(storageDirectory, "storageDirectory");
        Objects.requireNonNull(activeSessionFile, "activeSessionFile");
    }

    public static JsonStorageConfig defaults() {
        return new JsonStorageConfig("json", "active-session.json");
    }
}
