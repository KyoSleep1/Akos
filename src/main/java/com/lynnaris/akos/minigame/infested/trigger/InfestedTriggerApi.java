package com.lynnaris.akos.minigame.infested.trigger;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.lynnaris.akos.game.GameLifecycleState;
import com.lynnaris.akos.game.GameManager;
import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.game.team.TeamSession;
import com.lynnaris.akos.minigame.infested.InfestedMinigame;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import com.lynnaris.akos.minigame.infested.state.InfestedState;
import com.lynnaris.akos.minigame.infested.system.InfestedSystem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class InfestedTriggerApi {

    private static final Object LOCK = new Object();
    private static final String ZONE_TWO_ACCESS_REJECTION =
        "You need the key. Search the boxes and lockers.";
    private static final Map<UUID, PlayerRef> QUEUED_PLAYERS = new LinkedHashMap<>();
    private static int runtimeTargetPlayerCount = 1;

    private InfestedTriggerApi() {
    }

    public static void setRuntimeTargetPlayerCount(int playerCount) {
        synchronized (LOCK) {
            runtimeTargetPlayerCount = Math.clamp(playerCount, TeamSession.MIN_PLAYERS,
                TeamSession.MAX_PLAYERS);
            trimQueueIfNeeded();
            tryStartQueuedPlayers();
        }
    }

    public static int getRuntimeTargetPlayerCount() {
        synchronized (LOCK) {
            return runtimeTargetPlayerCount;
        }
    }

    public static void enter(String triggerId, PlayerRef playerRef) {
        if (InfestedArena.START_QUEUE_TRIGGER_ID.equals(triggerId)) {
            enterStartQueue(playerRef);
            return;
        }

        if (InfestedArena.ZONE_TWO_TRIGGER_ID.equals(triggerId)) {
            enterZoneTwo(playerRef);
            return;
        }

        if (InfestedArena.FINAL_TRIGGER_ID.equals(triggerId)) {
            enterFinal(playerRef);
        }
    }

    public static void leave(String triggerId, PlayerRef playerRef) {
        if (InfestedArena.START_QUEUE_TRIGGER_ID.equals(triggerId)) {
            leaveStartQueue(playerRef);
            return;
        }

        if (InfestedArena.ZONE_TWO_TRIGGER_ID.equals(triggerId)) {
            leaveZoneTwo(playerRef);
            return;
        }

        if (InfestedArena.FINAL_TRIGGER_ID.equals(triggerId)) {
            leaveFinal(playerRef);
        }
    }

    public static void enterStartQueue(PlayerRef playerRef) {
        if (playerRef == null) {
            return;
        }

        synchronized (LOCK) {
            if (!GameManager.getCurrentState().canStartNewSession()) {
                return;
            }

            QUEUED_PLAYERS.put(playerRef.getUuid(), playerRef);
            tryStartQueuedPlayers();
        }
    }

    public static void leaveStartQueue(PlayerRef playerRef) {
        if (playerRef == null) {
            return;
        }

        synchronized (LOCK) {
            QUEUED_PLAYERS.remove(playerRef.getUuid());
        }
    }

    public static void enterZoneTwo(PlayerRef playerRef) {
        if (playerRef == null || GameManager.getCurrentState() != GameLifecycleState.RUNNING) {
            return;
        }

        GameSession session = GameManager.getCurrentSession().orElse(null);

        if (session == null || !InfestedMinigame.ID.equals(session.getMinigameId())) {
            return;
        }

        PlayerSessionState playerState = session.findPlayer(playerRef.getUuid()).orElse(null);

        if (playerState == null || !playerState.isAlive()) {
            return;
        }

        InfestedState state = InfestedState.load(session);

        if (!state.isAccessCardAcquired()) {
            playerRef.sendMessage(Message.raw(ZONE_TWO_ACCESS_REJECTION));
            return;
        }

        setActivePresence(playerRef, true, ActivePresenceZone.ZONE_TWO);
    }

    public static void leaveZoneTwo(PlayerRef playerRef) {
        setActivePresence(playerRef, false, ActivePresenceZone.ZONE_TWO);
    }

    public static void enterFinal(PlayerRef playerRef) {
        // Completion now happens on the final organ feed instead of an exit trigger.
    }

    public static void leaveFinal(PlayerRef playerRef) {
        // Completion now happens on the final organ feed instead of an exit trigger.
    }

    public static void clearQueue() {
        synchronized (LOCK) {
            QUEUED_PLAYERS.clear();
        }
    }

    public static List<PlayerRef> getQueuedPlayers() {
        synchronized (LOCK) {
            return List.copyOf(QUEUED_PLAYERS.values());
        }
    }

    private static void setActivePresence(PlayerRef playerRef, boolean present, ActivePresenceZone zone) {
        if (playerRef == null || GameManager.getCurrentState() != GameLifecycleState.RUNNING) {
            return;
        }

        GameSession session = GameManager.getCurrentSession().orElse(null);

        if (session == null || !InfestedMinigame.ID.equals(session.getMinigameId())) {
            return;
        }

        PlayerSessionState playerState = session.findPlayer(playerRef.getUuid()).orElse(null);

        if (playerState == null || !playerState.isAlive()) {
            return;
        }

        InfestedState state = InfestedState.load(session);

        if (zone == ActivePresenceZone.ZONE_TWO) {
            state.setZoneTwoPresence(playerRef.getUuid(), present);

            if (present && state.areAlivePlayersPresentInZoneTwo(session)) {
                InfestedSystem.transitionToZoneTwo(session, state);
                return;
            }
        } else {
            state.setFinalPresence(playerRef.getUuid(), present);

            if (present && state.areAlivePlayersPresentInFinal(session)) {
                GameManager.completeActiveMinigame(InfestedArena.FINAL_TRIGGER_ID);
                return;
            }
        }

        state.save(session);
        GameManager.saveNow();
    }

    private static void tryStartQueuedPlayers() {
        if (!GameManager.getCurrentState().canStartNewSession()) {
            QUEUED_PLAYERS.clear();
            return;
        }

        if (QUEUED_PLAYERS.size() < runtimeTargetPlayerCount) {
            return;
        }

        List<PlayerSessionState> players = new ArrayList<>();
        int selected = 0;

        for (PlayerRef playerRef : new LinkedHashSet<>(QUEUED_PLAYERS.values())) {
            if (playerRef == null || selected >= runtimeTargetPlayerCount) {
                continue;
            }

            players.add(PlayerSessionState.registered(playerRef.getUuid(), playerRef.getUsername()));
            selected++;
        }

        QUEUED_PLAYERS.clear();

        if (players.isEmpty()) {
            return;
        }

        GameManager.start(InfestedMinigame.ID, new TeamSession(players));
    }

    private static void trimQueueIfNeeded() {
        if (QUEUED_PLAYERS.size() <= TeamSession.MAX_PLAYERS) {
            return;
        }

        List<UUID> queuedIds = List.copyOf(QUEUED_PLAYERS.keySet());

        for (int index = TeamSession.MAX_PLAYERS; index < queuedIds.size(); index++) {
            QUEUED_PLAYERS.remove(queuedIds.get(index));
        }
    }

    private enum ActivePresenceZone {
        ZONE_TWO,
        FINAL
    }
}
