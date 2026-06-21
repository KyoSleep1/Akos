package com.lynnaris.akos.game.util.item;

import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.lynnaris.akos.game.exception.SessionValidationException;
import java.util.Set;

public final class GameItemUtil {

    private GameItemUtil() {
    }

    public static void validateItems(Set<String> itemIds) {
        for (String itemId : itemIds) {
            requireItem(itemId);
        }
    }

    public static void requireItem(String itemId) {
        Item item = Item.getAssetMap().getAsset(itemId);
        if (item == null) {
            throw new SessionValidationException("Item '" + itemId + "' is required.");
        }
    }
}
