package com.lynnaris.akos.game.system;

import com.hypixel.hytale.server.core.event.events.ecs.InteractivelyPickupItemEvent;

public final class GameItemPickupGuardSystem extends AbstractAdventurePlayerGuardSystem<InteractivelyPickupItemEvent> {

    public GameItemPickupGuardSystem() {
        super(InteractivelyPickupItemEvent.class);
    }
}
