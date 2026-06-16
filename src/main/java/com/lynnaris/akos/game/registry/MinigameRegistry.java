package com.lynnaris.akos.game.registry;

import com.lynnaris.akos.game.exception.MinigameRegistryException;
import com.lynnaris.akos.minigame.MinigameDefinition;

import java.util.Collection;
import java.util.Optional;

public interface MinigameRegistry {

    void register(MinigameDefinition definition);

    Optional<MinigameDefinition> find(String gameId);

    Collection<MinigameDefinition> getAll();

    default MinigameDefinition get(String gameId) {
        return find(gameId).orElseThrow(
            () -> new MinigameRegistryException("No minigame is registered with id '" + gameId + "'.")
        );
    }
}
