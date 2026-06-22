package com.lynnaris.akos.minigame.infested.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.util.block.GameBlockUtil;
import com.lynnaris.akos.minigame.infested.InfestedMinigame;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import com.lynnaris.akos.minigame.infested.config.InfestedAssets;
import com.lynnaris.akos.minigame.infested.state.BodyState;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.state.SearchableContainerState;
import java.util.Optional;
import org.joml.Vector3i;
import org.joml.Vector3ic;

public final class InfestedInteractionSupport {

    private InfestedInteractionSupport() {
    }

    public static Optional<GameSession> findRunningSession() {
        Optional<GameSession> currentSession = GameManager.getCurrentSession();

        if (currentSession.isEmpty()
            || GameManager.getCurrentState() != GameLifecycleState.RUNNING
            || !InfestedMinigame.ID.equals(currentSession.get().getMinigameId())) {
            return Optional.empty();
        }

        return currentSession;
    }

    public static Player resolvePlayer(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        InteractionContext context
    ) {
        Ref<EntityStore> entityRef = resolveEntityRef(index, chunk, context);
        return entityRef == null ? null : store.getComponent(entityRef, Player.getComponentType());
    }

    public static PlayerRef resolvePlayerRef(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        Store<EntityStore> store,
        InteractionContext context
    ) {
        Ref<EntityStore> entityRef = resolveEntityRef(index, chunk, context);
        return entityRef == null ? null : store.getComponent(entityRef, PlayerRef.getComponentType());
    }

    public static boolean isEligiblePlayer(GameSession session, Player player, PlayerRef playerRef) {
        return player != null
            && playerRef != null
            && player.getGameMode() == GameMode.Adventure
            && session.findPlayer(playerRef.getUuid()).isPresent();
    }

    public static boolean handleSearchTarget(
        GameSession session,
        InfestedState state,
        PlayerRef playerRef,
        Store<EntityStore> store,
        Vector3ic targetBlock
    ) {
        Optional<SearchableContainerState> containerState = state.findContainerNear(targetBlock);

        if (containerState.isPresent()) {
            InfestedSystem.handleContainerInteraction(session, state, containerState.get(), playerRef, store);
            return true;
        }

        Optional<BodyState> bodyState = state.findBodyAt(targetBlock);

        if (bodyState.isPresent()) {
            InfestedSystem.handleBodyInteraction(session, state, bodyState.get(), playerRef, store);
            return true;
        }

        return false;
    }

    public static boolean isVisceralBlock(World world, Vector3ic targetBlock) {
        if (world == null || targetBlock == null) {
            return false;
        }

        if (GameBlockUtil.matches(InfestedArena.VISCERAL_DOOR_POSITION, targetBlock)) {
            return true;
        }

        var blockType = world.getBlockType(new Vector3i(targetBlock));
        return blockType != null && InfestedAssets.VISCERAL_DOOR_BLOCK_ID.equals(blockType.getId());
    }

    private static Ref<EntityStore> resolveEntityRef(
        int index,
        ArchetypeChunk<EntityStore> chunk,
        InteractionContext context
    ) {
        Ref<EntityStore> entityRef = context == null ? null : context.getEntity();
        return entityRef == null ? chunk.getReferenceTo(index) : entityRef;
    }
}
