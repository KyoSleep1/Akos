package com.lynnaris.akos.minigame.visceral.config;

import org.joml.Vector3i;
import java.util.List;
import java.util.Set;

public final class VisceralKeyArena {

    public static final VisceralKeyArenaConfig DEFAULT = new VisceralKeyArenaConfig(
        new Vector3i(139, 55, -2),
        VisceralKeyAssets.DOOR_OPEN_STATE,
        Set.of("visceral_key_exit", "first_exit", "first_complete"),
        List.of(
            new Vector3i(136, 55, -51),
            new Vector3i(136, 55, -46),
            new Vector3i(135, 55, -43),
            new Vector3i(128, 55, -44),
            new Vector3i(112, 53, -45),
            new Vector3i(109, 53, -50),
            new Vector3i(102, 53, -53),
            new Vector3i(104, 53, -45),
            new Vector3i(104, 53, -38),
            new Vector3i(115, 55, -36),
            new Vector3i(112, 55, -36),
            new Vector3i(110, 55, -24),
            new Vector3i(128, 55, -25),
            new Vector3i(119, 55, -28),
            new Vector3i(125, 55, -35),
            new Vector3i(140, 55, -24),
            new Vector3i(141, 55, -30),
            new Vector3i(139, 55, -36),
            new Vector3i(133, 55, -32),
            new Vector3i(122, 58, -53),
            new Vector3i(118, 58, -57),
            new Vector3i(123, 58, -60),
            new Vector3i(128, 58, -55),
            new Vector3i(127, 55, 29),
            new Vector3i(135, 55, 32),
            new Vector3i(138, 58, 17),
            new Vector3i(151, 58, 17),
            new Vector3i(150, 55, 24),
            new Vector3i(149, 55, 30),
            new Vector3i(143, 55, 55),
            new Vector3i(153, 55, 50),
            new Vector3i(153, 55, 40),
            new Vector3i(142, 56, 47),
            new Vector3i(139, 55, 42),
            new Vector3i(133, 55, 48),
            new Vector3i(122, 55, 46),
            new Vector3i(113, 55, 43),
            new Vector3i(111, 55, 33),
            new Vector3i(110, 55, 25),
            new Vector3i(119, 55, 25),
            new Vector3i(111, 55, 15),
            new Vector3i(108, 55, 33),
            new Vector3i(103, 55, 37),
            new Vector3i(105, 55, 30),
            new Vector3i(103, 55, 20),
            new Vector3i(98, 55, 23),
            new Vector3i(119, 55, 21),
            new Vector3i(133, 55, 22),
            new Vector3i(124, 55, 41),
            new Vector3i(133, 55, 39),
            new Vector3i(121, 55, 33)
        )
    );

    private VisceralKeyArena() {
    }

    public static String bodyId(int index) {
        return "body_" + String.format("%03d", index + 1);
    }
}
