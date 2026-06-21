package com.lynnaris.akos.game.system;

import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;

public final class GameBlockPlaceGuardSystem extends AbstractAdventurePlayerGuardSystem<PlaceBlockEvent> {

    public GameBlockPlaceGuardSystem() {
        super(PlaceBlockEvent.class);
    }
}
