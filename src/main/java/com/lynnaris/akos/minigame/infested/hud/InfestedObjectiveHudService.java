package com.lynnaris.akos.minigame.infested.hud;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.history.MatchHistoryEntry;
import com.lynnaris.akos.game.history.MatchParticipantSnapshot;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.util.player.GamePlayerUtil;
import com.lynnaris.akos.minigame.infested.InfestedMinigame;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

public final class InfestedObjectiveHudService {

    public static final String HUD_KEY = "akos:infested_objective";
    private static final int HUD_Z_ORDER = 50;

    private InfestedObjectiveHudService() {
    }

    public static void showOrUpdateSessionHud(GameSession session, InfestedState state) {
        String text = buildSessionText(state, session.getAccumulatedActiveTime());
        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) ->
            showOrUpdate(playerRef, store, playerRefComponent, text));
    }

    public static void showLobbyHudForSessionPlayers(GameSession session, Duration previousTime) {
        String text = buildLobbyText(previousTime);
        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) ->
            showOrUpdate(playerRef, store, playerRefComponent, text));
    }

    public static void showLobbyHud(Store<EntityStore> store, Ref<EntityStore> playerRefComponent) {
        if (store == null || playerRefComponent == null || !playerRefComponent.isValid()) {
            return;
        }

        Player player = store.getComponent(playerRefComponent, Player.getComponentType());
        PlayerRef playerRef = store.getComponent(playerRefComponent, PlayerRef.getComponentType());

        if (player == null || playerRef == null) {
            return;
        }

        if (GameManager.getCurrentSession()
            .filter(session -> session.findPlayer(playerRef.getUuid()).isPresent())
            .filter(session -> InfestedMinigame.ID.equals(session.getMinigameId()))
            .isPresent()) {
            return;
        }

        showOrUpdate(playerRef, store, playerRefComponent, buildLobbyText(previousInfestedTime(playerRef.getUuid())));
    }

    public static void removeSessionHud(GameSession session) {
        GamePlayerUtil.forRegisteredPlayer(session, (playerRef, store, playerRefComponent) -> {
            Player player = store.getComponent(playerRefComponent, Player.getComponentType());

            if (player != null) {
                player.getHudManager().removeCustomHud(playerRef, HUD_KEY);
            }
        });
    }

    public static String objectiveText(String objectiveKey) {
        return switch (objectiveKey) {
            case InfestedState.OBJECTIVE_FIND_ACCESS_CARD -> "Objective: Find an Access Card";
            case InfestedState.OBJECTIVE_OPEN_ACCESS_DOOR -> "Objective: Open the locked door";
            case InfestedState.OBJECTIVE_REACH_ZONE_TWO -> "Objective: Reach the next zone";
            case InfestedState.OBJECTIVE_FIND_ORGANS -> "Objective: Find the required organs";
            case InfestedState.OBJECTIVE_PLACE_ORGANS -> "Feed the Visceral Door with organs";
            case InfestedState.OBJECTIVE_ESCAPE -> "Objective: Reach the escape zone";
            case InfestedState.OBJECTIVE_ESCAPE_FROM_SHIP -> "Objective: Escape from the ship";
            default -> "Objective: Escape from the ship";
        };
    }

    public static String formatDuration(Duration duration) {
        Duration safeDuration = duration == null || duration.isNegative() ? Duration.ZERO : duration;
        long totalSeconds = safeDuration.toSeconds();
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return minutes + ":" + String.format("%02d", seconds);
    }

    private static void showOrUpdate(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent,
        String text
    ) {
        Player player = store.getComponent(playerRefComponent, Player.getComponentType());

        if (player == null) {
            return;
        }

        InfestedObjectiveHud existingHud = existingHud(player);

        if (existingHud != null) {
            existingHud.updateText(text);
            return;
        }

        player.getHudManager().addCustomHud(
            playerRef,
            new InfestedObjectiveHud(playerRef, HUD_KEY, HUD_Z_ORDER, text)
        );
    }

    private static InfestedObjectiveHud existingHud(Player player) {
        var hud = player.getHudManager().getCustomHud(HUD_KEY);
        return hud instanceof InfestedObjectiveHud infestedHud ? infestedHud : null;
    }

    private static String buildSessionText(InfestedState state, Duration elapsedTime) {
        return "Objective: Escape from the ship"
            + "\n" + objectiveText(state.getCurrentObjectiveKey())
            + "\nElapsed: " + formatDuration(elapsedTime);
    }

    private static String buildLobbyText(Duration previousTime) {
        return "Objective: Escape from the ship"
            + "\nPrevious time: " + formatDuration(previousTime);
    }

    private static Duration previousInfestedTime(UUID playerId) {
        Optional<MatchHistoryEntry> previousEntry = GameManager.getRunHistory(InfestedMinigame.ID).stream()
            .filter(entry -> entry.participants().stream()
                .map(MatchParticipantSnapshot::playerId)
                .anyMatch(playerId::equals))
            .max(Comparator.comparing(MatchHistoryEntry::recordedAt));

        return previousEntry.map(MatchHistoryEntry::activeGameplayTime).orElse(Duration.ZERO);
    }

    public static void showLobbyHud(PlayerRef playerRef) {
        if (playerRef == null) {
            return;
        }

        GamePlayerUtil.forPlayer(playerRef, InfestedObjectiveHudService::showLobbyHud);
    }

    private static void showLobbyHud(
        PlayerRef playerRef,
        Store<EntityStore> store,
        Ref<EntityStore> playerRefComponent
    ) {
        showLobbyHud(store, playerRefComponent);
    }
}
