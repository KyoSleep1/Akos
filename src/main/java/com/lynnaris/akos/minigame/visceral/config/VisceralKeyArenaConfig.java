package com.lynnaris.akos.minigame.visceral.config;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.joml.Vector3i;

public record VisceralKeyArenaConfig(
    Vector3i doorPosition,
    String doorOpenState,
    Set<String> completionTriggerIds,
    List<Vector3i> corpsePositions
) {

    public VisceralKeyArenaConfig {
        if (doorOpenState == null || doorOpenState.isBlank()) {
            throw new IllegalArgumentException("Door open state cannot be blank.");
        }

        Objects.requireNonNull(doorPosition, "doorPosition");
        corpsePositions = List.copyOf(Objects.requireNonNull(corpsePositions, "corpsePositions"));

        if (corpsePositions.isEmpty()) {
            throw new IllegalArgumentException("Corpse positions cannot be empty.");
        }
    }
}
