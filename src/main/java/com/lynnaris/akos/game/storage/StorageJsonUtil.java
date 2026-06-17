package com.lynnaris.akos.game.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class StorageJsonUtil {

    private static Gson gson;

    private StorageJsonUtil() {
    }

    public static synchronized Gson getOrCreateGson() {
        if (gson == null) {
            gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantAdapter())
                .registerTypeAdapter(Duration.class, new DurationAdapter())
                .registerTypeAdapter(UUID.class, new UuidAdapter())
                .setPrettyPrinting()
                .create();
        }

        return gson;
    }

    public static JsonElement toJsonElement(Object value) {
        return deepCopy(getOrCreateGson().toJsonTree(value));
    }

    public static <T> T fromJsonElement(JsonElement value, Class<T> valueType) {
        Objects.requireNonNull(valueType, "valueType");
        return getOrCreateGson().fromJson(value, valueType);
    }

    public static <T> T fromJsonElement(JsonElement value, Type valueType) {
        Objects.requireNonNull(valueType, "valueType");
        return getOrCreateGson().fromJson(value, valueType);
    }

    public static JsonElement deepCopy(JsonElement value) {
        if (value == null || value.isJsonNull()) {
            return JsonNull.INSTANCE;
        }

        return value.deepCopy();
    }

    private static final class InstantAdapter extends TypeAdapter<Instant> {
        @Override
        public void write(JsonWriter out, Instant value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }

            out.value(value.toString());
        }

        @Override
        public Instant read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }

            return Instant.parse(in.nextString());
        }
    }

    private static final class DurationAdapter extends TypeAdapter<Duration> {
        @Override
        public void write(JsonWriter out, Duration value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }

            out.value(value.toString());
        }

        @Override
        public Duration read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }

            return Duration.parse(in.nextString());
        }
    }

    private static final class UuidAdapter extends TypeAdapter<UUID> {
        @Override
        public void write(JsonWriter out, UUID value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }

            out.value(value.toString());
        }

        @Override
        public UUID read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }

            return UUID.fromString(in.nextString());
        }
    }
}
