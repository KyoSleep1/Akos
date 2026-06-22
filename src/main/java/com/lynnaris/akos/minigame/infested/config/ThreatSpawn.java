package com.lynnaris.akos.minigame.infested.config;

import org.joml.Vector3i;

public record ThreatSpawn(int zone, Vector3i position, ThreatType threatType) {
}
