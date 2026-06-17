package com.lynnaris.akos.game.team;

import com.lynnaris.akos.game.exception.SessionValidationException;

public enum TeamSizeCategory {
    SOLO(1, "1p"),
    DUO(2, "2p"),
    TRIO(3, "3p"),
    SQUAD(4, "4p");

    private final int playerCount;
    private final String storageKey;

    TeamSizeCategory(int playerCount, String storageKey) {
        this.playerCount = playerCount;
        this.storageKey = storageKey;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public static TeamSizeCategory fromPlayerCount(int playerCount) {
        return switch (playerCount) {
            case 1 -> SOLO;
            case 2 -> DUO;
            case 3 -> TRIO;
            case 4 -> SQUAD;
            default -> throw new SessionValidationException(
                "Unsupported team size category for " + playerCount + " players."
            );
        };
    }

    public static TeamSizeCategory fromStorageKey(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            throw new SessionValidationException("Team size category key cannot be blank.");
        }

        for (TeamSizeCategory category : values()) {
            if (category.storageKey.equalsIgnoreCase(storageKey)) {
                return category;
            }
        }

        throw new SessionValidationException("Unknown team size category '" + storageKey + "'.");
    }
}
