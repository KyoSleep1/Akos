package com.lynnaris.akos.game.system;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathSystems;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.lynnaris.akos.Reference;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;
import java.util.Optional;
import java.util.logging.Level;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public final class PlayerDeathSessionSyncSystem extends DeathSystems.OnDeathSystem {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    @Override
    public Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }

    @Override
    public void onComponentAdded(
        @NonNullDecl Ref<EntityStore> entityRef,
        @NonNullDecl DeathComponent deathComponent,
        @NonNullDecl Store<EntityStore> store,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer
    ) {
        if (GameManager.getCurrentState() != GameLifecycleState.RUNNING) {
            return;
        }

        Player player = store.getComponent(entityRef, Player.getComponentType());
        PlayerRef playerRef = store.getComponent(entityRef, PlayerRef.getComponentType());

        if (player == null || playerRef == null) {
            return;
        }

        Optional<GameSession> session = GameManager.getCurrentSession();

        if (session.isEmpty()) {
            return;
        }

        Optional<PlayerSessionState> playerState = session.get().findPlayer(playerRef.getUuid());

        if (playerState.isEmpty() || playerState.get().isDead()) {
            return;
        }

        try {
            GameManager.markPlayerDead(playerRef.getUuid());
        } catch (RuntimeException exception) {
            LOGGER.at(Level.WARNING).log(Reference.LOG_PREFIX + " Could not sync AKOS player death.", exception);
        }
    }
}
