package com.lynnaris.akos.minigame.infested.hud;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import java.util.List;

public final class InfestedObjectiveHud extends CustomUIHud {

    private static final String OBJECTIVE_SELECTOR = "#objective.Text";
    private static final String DETAIL_SELECTOR = "#detail.Text";
    private static final String PLAYER_SELECTOR_PREFIX = "player";
    private static final String UI_TEMPLATE_PATH = "Huds/InfestedObjectiveHud.ui";
    private String objectiveText;
    private String detailText;
    private List<PlayerHudLine> playerLines;

    public InfestedObjectiveHud(
        PlayerRef playerRef,
        String key,
        int zOrder,
        String objectiveText,
        String detailText,
        List<PlayerHudLine> playerLines
    ) {
        super(playerRef, key, zOrder);
        this.objectiveText = objectiveText;
        this.detailText = detailText;
        this.playerLines = List.copyOf(playerLines);
    }

    public void update(String objectiveText, String detailText, List<PlayerHudLine> playerLines) {
        this.objectiveText = objectiveText;
        this.detailText = detailText;
        this.playerLines = List.copyOf(playerLines);
        UICommandBuilder builder = new UICommandBuilder();
        apply(builder);
        update(false, builder);
    }

    @Override
    protected void build(UICommandBuilder builder) {
        builder.append(UI_TEMPLATE_PATH);
        apply(builder);
    }

    private void apply(UICommandBuilder builder) {
        builder.set(OBJECTIVE_SELECTOR, objectiveText);
        builder.set(DETAIL_SELECTOR, detailText);

        for (int index = 0; index < 4; index++) {
            String selectorBase = "#" + PLAYER_SELECTOR_PREFIX + index;

            if (index < playerLines.size()) {
                PlayerHudLine line = playerLines.get(index);
                builder.set(selectorBase + ".TextSpans", Message.raw(line.text()).color(line.color()));
            } else {
                builder.set(selectorBase + ".Text", "");
            }
        }
    }

    public record PlayerHudLine(String text, String color) {
    }
}
