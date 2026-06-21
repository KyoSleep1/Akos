package com.lynnaris.akos.game.inventory;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public enum PlayerInventorySection {
    HOTBAR(InventoryComponent.HOTBAR_SECTION_ID),
    TOOLS(InventoryComponent.TOOLS_SECTION_ID),
    UTILITY(InventoryComponent.UTILITY_SECTION_ID),
    STORAGE(InventoryComponent.STORAGE_SECTION_ID),
    BACKPACK(InventoryComponent.BACKPACK_SECTION_ID),
    ARMOR(InventoryComponent.ARMOR_SECTION_ID);

    private final int sectionId;

    PlayerInventorySection(int sectionId) {
        this.sectionId = sectionId;
    }

    public int sectionId() {
        return sectionId;
    }

    public ComponentType<EntityStore, ? extends InventoryComponent> componentType() {
        return InventoryComponent.getComponentTypeById(sectionId);
    }
}
