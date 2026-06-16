package com.lynnaris.akos.game.registry;

import com.lynnaris.akos.game.exception.MinigameRegistryException;
import com.lynnaris.akos.minigame.MinigameDefinition;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryMinigameRegistry implements MinigameRegistry {

    private final Map<String, MinigameDefinition> definitions = new LinkedHashMap<>();

    @Override
    public void register(MinigameDefinition definition) {
        Objects.requireNonNull(definition, "definition");

        if (definitions.containsKey(definition.id())) {
            throw new MinigameRegistryException(
                "A minigame is already registered with id '" + definition.id() + "'."
            );
        }

        definitions.put(definition.id(), definition);
    }

    @Override
    public Optional<MinigameDefinition> find(String gameId) {
        return Optional.ofNullable(definitions.get(gameId));
    }

    @Override
    public Collection<MinigameDefinition> getAll() {
        return Collections.unmodifiableCollection(definitions.values());
    }
}
