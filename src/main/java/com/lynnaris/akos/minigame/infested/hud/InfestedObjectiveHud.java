package com.lynnaris.akos.minigame.infested.hud;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public final class InfestedObjectiveHud extends CustomUIHud {

    private static final String ROOT_SELECTOR = "akos_infested_objective_root";
    private String text;

    public InfestedObjectiveHud(PlayerRef playerRef, String key, int zOrder, String text) {
        super(playerRef, key, zOrder);
        this.text = text;
    }

    public void updateText(String text) {
        this.text = text;
        UICommandBuilder builder = new UICommandBuilder();
        builder.clear(ROOT_SELECTOR);
        builder.append(ROOT_SELECTOR, text);
        update(false, builder);
    }

    @Override
    protected void build(UICommandBuilder builder) {
        builder.append(ROOT_SELECTOR, text);
    }
}
