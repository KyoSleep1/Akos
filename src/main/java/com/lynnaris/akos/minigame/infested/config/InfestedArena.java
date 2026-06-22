package com.lynnaris.akos.minigame.infested.config;

import java.util.List;
import java.util.Set;
import org.joml.Vector3i;

public final class InfestedArena {

    public static final String START_QUEUE_TRIGGER_ID = "queue";
    public static final String ZONE_TWO_TRIGGER_ID = "zone_2";
    public static final String FINAL_TRIGGER_ID = "final";

    public static final String FIRST_WARP_ID = "first";
    public static final String SECOND_WARP_ID = "second";

    public static final Vector3i ACCESS_DOOR_POSITION = new Vector3i(240, 59, 202);
    public static final Vector3i VISCERAL_DOOR_POSITION = new Vector3i(258, 61, 61);
    public static final Set<String> COMPLETION_TRIGGER_IDS = Set.of(FINAL_TRIGGER_ID);

    public static final List<Vector3i> LOCKER_POSITIONS = List.of(
        position(213, 59, 191),
        position(214, 59, 210),
        position(216, 59, 221),
        position(210, 59, 226),
        position(218, 59, 231),
        position(241, 59, 228),
        position(220, 59, 173),
        position(262, 59, 217),
        position(220, 59, 225)
    );

    public static final List<Vector3i> CHEST_POSITIONS = List.of(
        position(216, 58, 202),
        position(213, 58, 191),
        position(223, 58, 186),
        position(217, 58, 180),
        position(274, 58, 208),
        position(264, 58, 230),
        position(219, 58, 214),
        position(225, 58, 223),
        position(231, 58, 212),
        position(246, 58, 185)
    );

    public static final List<Vector3i> CORPSE_POSITIONS = List.of(
        position(237, 61, 94),
        position(238, 61, 87),
        position(233, 61, 98),
        position(238, 61, 108),
        position(244, 61, 108),
        position(250, 61, 108),
        position(255, 61, 109),
        position(263, 61, 104),
        position(267, 61, 101),
        position(273, 61, 104),
        position(276, 61, 108),
        position(263, 61, 116),
        position(264, 62, 110),
        position(282, 61, 106),
        position(285, 64, 95),
        position(277, 64, 91),
        position(279, 64, 78),
        position(288, 64, 78),
        position(291, 64, 69),
        position(295, 65, 79),
        position(301, 64, 79),
        position(282, 61, 56),
        position(296, 60, 47),
        position(300, 60, 56),
        position(304, 61, 47),
        position(299, 60, 31),
        position(288, 60, 32),
        position(286, 57, 18),
        position(271, 58, 12),
        position(273, 57, 24),
        position(275, 57, 34),
        position(259, 61, 30),
        position(245, 61, 23),
        position(236, 61, 29),
        position(248, 61, 40),
        position(260, 61, 44),
        position(274, 60, 46),
        position(236, 61, 18),
        position(228, 59, 11),
        position(226, 59, 4),
        position(223, 59, 13),
        position(219, 60, 26),
        position(207, 60, 29),
        position(200, 60, 42),
        position(198, 60, 57),
        position(207, 61, 65),
        position(204, 61, 77),
        position(221, 61, 78),
        position(217, 61, 67),
        position(218, 60, 51),
        position(225, 61, 86),
        position(218, 61, 98),
        position(208, 61, 100),
        position(205, 61, 89),
        position(266, 61, 91),
        position(266, 64, 78),
        position(217, 60, 38),
        position(245, 64, 6)
    );

    public static final List<List<Vector3i>> DOOR_CLOSURE_GROUPS = List.of(
        List.of(
            position(216, 60, 49), position(211, 60, 55), position(206, 60, 49), position(210, 60, 44)),
        List.of(
            position(245, 64, 10), position(250, 62, 16), position(246, 62, 20), position(240, 62, 17)),
        List.of(
            position(284, 61, 53), position(278, 60, 48), position(285, 60, 42), position(288, 60, 47)),
        List.of(position(250, 61, 85), position(261, 61, 86), position(256, 61, 92)),
        List.of(
            position(216, 61, 92), position(212, 61, 88), position(217, 61, 82), position(223, 61, 89))
    );

    private static final List<ThreatSpawn> ZONE_ONE_SMALL = List.of(
        new ThreatSpawn(1, position(212, 59, 225), ThreatType.NORMAL),
        new ThreatSpawn(1, position(257, 59, 212), ThreatType.FAST)
    );

    private static final List<ThreatSpawn> ZONE_TWO_SMALL = List.of(
        new ThreatSpawn(2, position(235, 62, 90), ThreatType.FAST),
        new ThreatSpawn(2, position(278, 65, 76), ThreatType.NORMAL),
        new ThreatSpawn(2, position(274, 58, 32), ThreatType.FAST),
        new ThreatSpawn(2, position(219, 61, 29), ThreatType.SLOW)
    );

    private static final List<ThreatSpawn> ZONE_ONE_LARGE = List.of(
        new ThreatSpawn(1, position(212, 59, 225), ThreatType.FAST),
        new ThreatSpawn(1, position(245, 59, 180), ThreatType.NORMAL),
        new ThreatSpawn(1, position(257, 59, 212), ThreatType.NORMAL),
        new ThreatSpawn(1, position(221, 59, 187), ThreatType.SLOW)
    );

    private static final List<ThreatSpawn> ZONE_TWO_LARGE = List.of(
        new ThreatSpawn(2, position(235, 62, 90), ThreatType.FAST),
        new ThreatSpawn(2, position(278, 65, 76), ThreatType.NORMAL),
        new ThreatSpawn(2, position(274, 58, 32), ThreatType.FAST),
        new ThreatSpawn(2, position(219, 61, 29), ThreatType.SLOW),
        new ThreatSpawn(2, position(242, 65, 4), ThreatType.NORMAL),
        new ThreatSpawn(2, position(305, 62, 47), ThreatType.SLOW)
    );

    private InfestedArena() {
    }

    public static List<ThreatSpawn> zoneOneThreats(int playerCount) {
        return playerCount <= 2 ? ZONE_ONE_SMALL : ZONE_ONE_LARGE;
    }

    public static List<ThreatSpawn> zoneTwoThreats(int playerCount) {
        return playerCount <= 2 ? ZONE_TWO_SMALL : ZONE_TWO_LARGE;
    }

    public static String lockerId(int index) {
        return "locker_" + String.format("%03d", index + 1);
    }

    public static String chestId(int index) {
        return "chest_" + String.format("%03d", index + 1);
    }

    public static String bodyId(int index) {
        return "body_" + String.format("%03d", index + 1);
    }

    public static String doorClosureId(int index) {
        return "closure_" + String.format("%03d", index + 1);
    }

    public static String threatId(int zone, int index) {
        return "z" + zone + "_threat_" + String.format("%03d", index + 1);
    }

    private static Vector3i position(int x, int y, int z) {
        return new Vector3i(x, y, z);
    }
}
