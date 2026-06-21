package com.lynnaris.akos.minigame.visceral.state;

import com.lynnaris.akos.minigame.visceral.config.VisceralKeyArenaConfig;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyArena;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.joml.Vector3i;

public final class VisceralKeyLootTable {

    private VisceralKeyLootTable() {
    }

    public static Map<String, BodyState> createBodies(UUID sessionId, VisceralKeyArenaConfig arenaConfig) {
        List<Vector3i> corpsePositions = arenaConfig.corpsePositions();
        List<Integer> shuffledIndexes = new ArrayList<>();

        for (int index = 0; index < corpsePositions.size(); index++) {
            shuffledIndexes.add(index);
        }

        Random random = new Random(seed(sessionId));
        Collections.shuffle(shuffledIndexes, random);

        Map<Integer, OrganType> requiredLootByPosition = new LinkedHashMap<>();
        List<OrganType> requiredOrgans = OrganType.requiredOrgans();

        for (int index = 0; index < requiredOrgans.size(); index++) {
            requiredLootByPosition.put(shuffledIndexes.get(index), requiredOrgans.get(index));
        }

        Map<String, BodyState> bodies = new LinkedHashMap<>();

        for (int index = 0; index < corpsePositions.size(); index++) {
            OrganType organType = requiredLootByPosition.get(index);
            String lootItemId = organType == null ? VisceralKeyAssets.FLESH_ITEM_ID : organType.itemId();
            String bodyId = VisceralKeyArena.bodyId(index);
            bodies.put(bodyId, new BodyState(
                bodyId,
                corpsePositions.get(index),
                lootItemId,
                organType,
                random.nextInt(4) + 1
            ));
        }

        return bodies;
    }

    private static long seed(UUID sessionId) {
        return sessionId.getMostSignificantBits() ^ Long.rotateLeft(sessionId.getLeastSignificantBits(), 17);
    }
}
