package com.lynnaris.akos.game.util.inventory;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.inventory.PlayerInventorySection;

public final class GameInventoryUtil {

    private GameInventoryUtil() {
    }

    public static ItemContainer getInventoryContainer(
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        int sectionId
    ) {
        var componentType = InventoryComponent.getComponentTypeById(sectionId);

        if (componentType == null) {
            return null;
        }

        InventoryComponent inventory = store.getComponent(playerRefComponent, componentType);
        return inventory == null ? null : inventory.getInventory();
    }

    public static ItemContainer getInventoryContainer(
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        PlayerInventorySection section
    ) {
        return getInventoryContainer(store, playerRefComponent, section.sectionId());
    }

    public static ItemStack getHeldItem(Store<EntityStore> store, Ref<EntityStore> playerRefComponent) {
        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return ItemStack.EMPTY;
        }

        ItemStack heldItem = InventoryComponent.getItemInHand(store, playerRefComponent);
        return heldItem == null ? ItemStack.EMPTY : heldItem;
    }
}
