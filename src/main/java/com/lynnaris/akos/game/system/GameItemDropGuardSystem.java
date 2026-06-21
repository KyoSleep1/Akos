package com.lynnaris.akos.game.system;

import com.hypixel.hytale.server.core.event.events.ecs.DropItemEvent;

public final class GameItemDropGuardSystem extends AbstractAdventurePlayerGuardSystem<DropItemEvent.PlayerRequest> {
    public GameItemDropGuardSystem() {
        super(DropItemEvent.PlayerRequest.class);
    }
}
