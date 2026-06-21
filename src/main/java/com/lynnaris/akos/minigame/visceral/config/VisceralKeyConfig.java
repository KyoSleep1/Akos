package com.lynnaris.akos.minigame.visceral.config;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Set;

public final class VisceralKeyConfig {

    private final Duration timeLimit;
    private final Set<Integer> warningSeconds;
    private final VisceralKeyArenaConfig arenaConfig;

    private VisceralKeyConfig(Duration timeLimit, Set<Integer> warningSeconds, VisceralKeyArenaConfig arenaConfig) {
        this.timeLimit = timeLimit;
        this.warningSeconds = Set.copyOf(new LinkedHashSet<>(warningSeconds));
        this.arenaConfig = arenaConfig;
    }

    public static VisceralKeyConfig defaults() {
        return new VisceralKeyConfig(
            Duration.ofMinutes(3),
            Set.of(60, 30, 10, 5, 4, 3, 2, 1),
            VisceralKeyArena.DEFAULT
        );
    }

    public Duration timeLimit() {
        return timeLimit;
    }

    public Set<Integer> warningSeconds() {
        return warningSeconds;
    }

    public VisceralKeyArenaConfig arenaConfig() {
        return arenaConfig;
    }
}
