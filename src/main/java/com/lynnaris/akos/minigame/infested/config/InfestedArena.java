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
        v(213, 59, 191),
        v(214, 59, 210),
        v(216, 59, 221),
        v(210, 59, 226),
        v(218, 59, 231),
        v(241, 59, 228),
        v(220, 59, 173),
        v(262, 59, 217),
        v(220, 59, 225)
    );

    public static final List<Vector3i> CHEST_POSITIONS = List.of(
        v(216, 58, 202),
        v(213, 58, 191),
        v(223, 58, 186),
        v(217, 58, 180),
        v(274, 58, 208),
        v(264, 58, 230),
        v(219, 58, 214),
        v(225, 58, 223),
        v(231, 58, 212),
        v(246, 58, 185)
    );

    public static final List<Vector3i> CORPSE_POSITIONS = List.of(
        v(237, 61, 94),
        v(238, 61, 87),
        v(233, 61, 98),
        v(238, 61, 108),
        v(244, 61, 108),
        v(250, 61, 108),
        v(255, 61, 109),
        v(263, 61, 104),
        v(267, 61, 101),
        v(273, 61, 104),
        v(276, 61, 108),
        v(263, 61, 116),
        v(264, 62, 110),
        v(282, 61, 106),
        v(285, 64, 95),
        v(277, 64, 91),
        v(279, 64, 78),
        v(288, 64, 78),
        v(291, 64, 69),
        v(295, 65, 79),
        v(301, 64, 79),
        v(282, 61, 56),
        v(296, 60, 47),
        v(300, 60, 56),
        v(304, 61, 47),
        v(299, 60, 31),
        v(288, 60, 32),
        v(286, 57, 18),
        v(271, 58, 12),
        v(273, 57, 24),
        v(275, 57, 34),
        v(259, 61, 30),
        v(245, 61, 23),
        v(236, 61, 29),
        v(248, 61, 40),
        v(260, 61, 44),
        v(274, 60, 46),
        v(236, 61, 18),
        v(228, 59, 11),
        v(226, 59, 4),
        v(223, 59, 13),
        v(219, 60, 26),
        v(207, 60, 29),
        v(200, 60, 42),
        v(198, 60, 57),
        v(207, 61, 65),
        v(204, 61, 77),
        v(221, 61, 78),
        v(217, 61, 67),
        v(218, 60, 51),
        v(225, 61, 86),
        v(218, 61, 98),
        v(208, 61, 100),
        v(205, 61, 89),
        v(266, 61, 91),
        v(266, 64, 78),
        v(217, 60, 38),
        v(245, 64, 6)
    );

    public static final List<List<Vector3i>> DOOR_CLOSURE_GROUPS = List.of(
        List.of(v(216, 60, 49), v(211, 60, 55), v(206, 60, 49), v(210, 60, 44)),
        List.of(v(245, 64, 10), v(250, 62, 16), v(246, 62, 20), v(240, 62, 17)),
        List.of(v(284, 61, 53), v(278, 60, 48), v(285, 60, 42), v(288, 60, 47)),
        List.of(v(250, 61, 85), v(261, 61, 86), v(256, 61, 92)),
        List.of(v(216, 61, 92), v(212, 61, 88), v(217, 61, 82), v(223, 61, 89))
    );

    private static final List<ThreatSpawn> ZONE_ONE_SMALL = List.of(
        new ThreatSpawn(1, v(212, 59, 225), ThreatType.NORMAL),
        new ThreatSpawn(1, v(257, 59, 212), ThreatType.FAST)
    );

    private static final List<ThreatSpawn> ZONE_TWO_SMALL = List.of(
        new ThreatSpawn(2, v(235, 62, 90), ThreatType.FAST),
        new ThreatSpawn(2, v(278, 65, 76), ThreatType.NORMAL),
        new ThreatSpawn(2, v(274, 58, 32), ThreatType.FAST),
        new ThreatSpawn(2, v(219, 61, 29), ThreatType.SLOW)
    );

    private static final List<ThreatSpawn> ZONE_ONE_LARGE = List.of(
        new ThreatSpawn(1, v(212, 59, 225), ThreatType.FAST),
        new ThreatSpawn(1, v(245, 59, 180), ThreatType.NORMAL),
        new ThreatSpawn(1, v(257, 59, 212), ThreatType.NORMAL),
        new ThreatSpawn(1, v(221, 59, 187), ThreatType.SLOW)
    );

    private static final List<ThreatSpawn> ZONE_TWO_LARGE = List.of(
        new ThreatSpawn(2, v(235, 62, 90), ThreatType.FAST),
        new ThreatSpawn(2, v(278, 65, 76), ThreatType.NORMAL),
        new ThreatSpawn(2, v(274, 58, 32), ThreatType.FAST),
        new ThreatSpawn(2, v(219, 61, 29), ThreatType.SLOW),
        new ThreatSpawn(2, v(242, 65, 4), ThreatType.NORMAL),
        new ThreatSpawn(2, v(305, 62, 47), ThreatType.SLOW)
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

    private static Vector3i v(int x, int y, int z) {
        return new Vector3i(x, y, z);
    }
}
