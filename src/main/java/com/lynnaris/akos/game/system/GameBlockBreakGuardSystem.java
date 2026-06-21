package com.lynnaris.akos.game.system;

import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;

public final class GameBlockBreakGuardSystem extends AbstractAdventurePlayerGuardSystem<BreakBlockEvent> {

    public GameBlockBreakGuardSystem() {
        super(BreakBlockEvent.class);
    }
}
