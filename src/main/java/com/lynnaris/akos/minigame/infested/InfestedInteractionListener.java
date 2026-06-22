package com.lynnaris.akos.minigame.infested;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.MouseButtonState;
import com.hypixel.hytale.protocol.MouseButtonType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerMouseButtonEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.AkosPlugin;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.system.InfestedInteractionSupport;
import java.util.Objects;

public final class InfestedInteractionListener {

    private InfestedInteractionListener() {
    }

    public static void init(AkosPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        plugin.getEventRegistry().registerGlobal(PlayerInteractEvent.class, InfestedInteractionListener::onPlayerInteract);
        plugin.getEventRegistry().registerGlobal(
            PlayerMouseButtonEvent.class,
            InfestedInteractionListener::onPlayerMouseButton
        );
    }

    private static void onPlayerInteract(PlayerInteractEvent event) {
        if (event == null
            || event.getTargetBlock() == null
            || (event.getActionType() != InteractionType.Secondary && event.getActionType() != InteractionType.Use)) {
            return;
        }

        if (GameManager.getCurrentState() != GameLifecycleState.RUNNING) {
            return;
        }

        GameSession session = GameManager.getCurrentSession().orElse(null);

        if (session == null || !InfestedMinigame.ID.equals(session.getMinigameId())) {
            return;
        }

        Ref<EntityStore> playerRefComponent = event.getPlayerRef();

        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return;
        }

        Store<EntityStore> store = playerRefComponent.getStore();
        Player player = event.getPlayer();
        PlayerRef playerRef = store.getComponent(playerRefComponent, PlayerRef.getComponentType());

        if (player == null
            || playerRef == null
            || player.getGameMode() != GameMode.Adventure
            || session.findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        InfestedState state = InfestedState.load(session);
        handleTargetBlock(event.getTargetBlock(), event::setCancelled, session, state, playerRef, store);
    }

    private static void onPlayerMouseButton(PlayerMouseButtonEvent event) {
        if (event == null
            || event.getTargetBlock() == null
            || event.getMouseButton() == null
            || event.getMouseButton().state != MouseButtonState.Pressed
            || event.getMouseButton().mouseButtonType != MouseButtonType.Right) {
            return;
        }

        if (GameManager.getCurrentState() != GameLifecycleState.RUNNING) {
            return;
        }

        GameSession session = GameManager.getCurrentSession().orElse(null);

        if (session == null || !InfestedMinigame.ID.equals(session.getMinigameId())) {
            return;
        }

        Ref<EntityStore> playerRefComponent = event.getPlayerRef();

        if (playerRefComponent == null || !playerRefComponent.isValid()) {
            return;
        }

        Store<EntityStore> store = playerRefComponent.getStore();
        Player player = event.getPlayer();
        PlayerRef playerRef = event.getPlayerRefComponent();

        if (player == null
            || playerRef == null
            || player.getGameMode() != GameMode.Adventure
            || session.findPlayer(playerRef.getUuid()).isEmpty()) {
            return;
        }

        InfestedState state = InfestedState.load(session);
        handleTargetBlock(event.getTargetBlock(), event::setCancelled, session, state, playerRef, store);
    }

    private static void handleTargetBlock(
        org.joml.Vector3ic targetBlock,
        java.util.function.Consumer<Boolean> cancelAction,
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        Store<EntityStore> store
    ) {
        if (InfestedInteractionSupport.handleSearchTarget(session, state, playerRef, store, targetBlock)) {
            cancelAction.accept(true);
        }
    }
}
