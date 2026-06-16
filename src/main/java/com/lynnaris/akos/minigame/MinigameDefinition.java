package com.lynnaris.akos.minigame;

import com.lynnaris.akos.game.exception.MinigameRegistryException;

import java.util.Objects;
import java.util.function.Supplier;

public record MinigameDefinition(String id, Supplier<? extends AbstractMinigame> factory) {

    public MinigameDefinition {
        if (id == null || id.isBlank()) {
            throw new MinigameRegistryException("Minigame id cannot be blank.");
        }

        Objects.requireNonNull(factory, "factory");
    }

    public AbstractMinigame create(boolean nullCheck) {
        AbstractMinigame minigame = factory.get();

        if (minigame == null) {
            if (nullCheck) {
                throw new MinigameRegistryException("Minigame factory for '" + id + "' returned null.");
            }
        }

        return minigame;
    }

    public AbstractMinigame create() {
        return create(true);
    }
}
