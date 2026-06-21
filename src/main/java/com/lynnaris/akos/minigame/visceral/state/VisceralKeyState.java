package com.lynnaris.akos.minigame.visceral.state;

import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyArenaConfig;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyAssets;
import com.lynnaris.akos.minigame.visceral.config.VisceralKeyConfig;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.joml.Vector3i;
import org.joml.Vector3ic;

public final class VisceralKeyState {

    public static final int SCHEMA_VERSION = 1;
    public static final String KEY = "visceral_key:state";

    private int schemaVersion;
    private UUID worldId;
    private boolean doorOpened;
    private boolean failureTriggered;
    private boolean completionTriggered;
    private String completionTriggerId;
    private Long completionTriggeredAtActiveSecond;
    private List<OrganType> requiredOrgans;
    private String defaultLootItemId;
    private Map<String, BodyState> bodies;
    private Map<OrganType, DoorOrganState> doorOrgans;
    private Set<Integer> warningsSent;
    private Map<UUID, PlayerOrganCarryState> players;

    private VisceralKeyState() {
    }

    public static VisceralKeyState create(GameSession session, VisceralKeyConfig config) {
        VisceralKeyState state = new VisceralKeyState();
        state.schemaVersion = SCHEMA_VERSION;
        state.requiredOrgans = List.copyOf(OrganType.requiredOrgans());
        state.defaultLootItemId = VisceralKeyAssets.FLESH_ITEM_ID;
        state.bodies = VisceralKeyLootTable.createBodies(session.getSessionId(), config.arenaConfig());
        state.doorOrgans = new EnumMap<>(OrganType.class);
        state.warningsSent = new LinkedHashSet<>();
        state.players = new LinkedHashMap<>();

        for (OrganType organType : OrganType.requiredOrgans()) {
            state.doorOrgans.put(organType, new DoorOrganState(organType));
        }

        for (PlayerSessionState playerState : session.getRegisteredPlayers()) {
            state.players.put(playerState.getPlayerId(), new PlayerOrganCarryState());
        }

        state.validate();
        return state;
    }

    public static VisceralKeyState load(GameSession session) {
        VisceralKeyState state = session.getMinigameState(KEY, VisceralKeyState.class)
            .orElseThrow(() -> new GameLifecycleException("Missing Visceral Key session state."));
        state.validate();
        return state;
    }

    public static VisceralKeyState getOrCreate(GameSession session, VisceralKeyConfig config) {
        Optional<VisceralKeyState> persistedState = session.getMinigameState(
            KEY,
            VisceralKeyState.class
        );

        if (persistedState.isPresent()) {
            VisceralKeyState state = persistedState.get();
            state.validate();
            return state;
        }

        VisceralKeyState state = create(session, config);
        state.save(session);
        return state;
    }

    public void save(GameSession session) {
        validate();
        session.putMinigameState(KEY, this);
    }

    public void validate() {
        ensureCollections();

        if (schemaVersion != SCHEMA_VERSION) {
            throw new SessionValidationException("Unsupported Visceral Key state schema: " + schemaVersion + ".");
        }

        if (!new HashSet<>(requiredOrgans).containsAll(OrganType.requiredOrgans())) {
            throw new SessionValidationException("Visceral Key state is missing required organs.");
        }

        if (bodies.isEmpty()) {
            throw new SessionValidationException("Visceral Key state must contain bodies.");
        }

        for (OrganType organType : OrganType.requiredOrgans()) {
            if (!doorOrgans.containsKey(organType)) {
                throw new SessionValidationException("Visceral Key door is missing organ state for " + organType + ".");
            }
        }
    }

    public int getSchemaVersion() {
        return schemaVersion;
    }

    public UUID getWorldId() {
        return worldId;
    }

    public void setWorldId(UUID worldId) {
        this.worldId = worldId;
    }

    public boolean isDoorOpened() {
        return doorOpened;
    }

    public boolean isFailureTriggered() {
        return failureTriggered;
    }

    public boolean isCompletionTriggered() {
        return completionTriggered;
    }

    public String getCompletionTriggerId() {
        return completionTriggerId;
    }

    public Long getCompletionTriggeredAtActiveSecond() {
        return completionTriggeredAtActiveSecond;
    }

    public List<OrganType> getRequiredOrgans() {
        ensureCollections();
        return Collections.unmodifiableList(requiredOrgans);
    }

    public Collection<BodyState> getBodies() {
        ensureCollections();
        return Collections.unmodifiableCollection(bodies.values());
    }

    public Map<OrganType, DoorOrganState> getDoorOrgans() {
        ensureCollections();
        return Collections.unmodifiableMap(doorOrgans);
    }

    public Set<Integer> getWarningsSent() {
        ensureCollections();
        return Collections.unmodifiableSet(warningsSent);
    }

    public Optional<BodyState> findBody(String bodyId) {
        ensureCollections();
        return Optional.ofNullable(bodies.get(bodyId));
    }

    public Optional<BodyState> findBodyAt(Vector3ic targetBlock) {
        ensureCollections();
        return bodies.values().stream()
            .filter(body -> matches(body.getBlockPosition(), targetBlock))
            .findFirst();
    }

    public boolean isArenaProtectedBlock(Vector3ic targetBlock, VisceralKeyArenaConfig arenaConfig) {
        return matches(arenaConfig.doorPosition(), targetBlock) || findBodyAt(targetBlock).isPresent();
    }

    public void markBodyOpened(String bodyId, UUID playerId) {
        BodyState bodyState = bodies.get(bodyId);

        if (bodyState == null) {
            throw new SessionValidationException("Unknown Visceral Key body id '" + bodyId + "'.");
        }

        if (bodyState.isOpened()) {
            return;
        }

        bodyState.markOpened(playerId);

        if (bodyState.getOrganType() != null) {
            playerState(playerId).recordAcquired(bodyState.getOrganType(), bodyId);
        }

    }

    public void markOrganPlaced(OrganType organType, UUID playerId, long activeSecond) {
        ensureCollections();
        DoorOrganState doorOrganState = doorOrgans.get(organType);

        if (doorOrganState == null) {
            throw new SessionValidationException("Unknown Visceral Key door organ '" + organType + "'.");
        }

        if (doorOrganState.isFilled()) {
            return;
        }

        doorOrganState.fill(playerId, activeSecond);
        playerState(playerId).recordPlaced(organType);

        if (allOrgansPlaced()) {
            doorOpened = true;
        }

    }

    public boolean allOrgansPlaced() {
        ensureCollections();
        return OrganType.requiredOrgans().stream()
            .allMatch(organType -> doorOrgans.containsKey(organType) && doorOrgans.get(organType).isFilled());
    }

    public boolean markWarningSent(int remainingSeconds) {
        ensureCollections();
        return warningsSent.add(remainingSeconds);
    }

    public boolean markFailureTriggered() {
        if (failureTriggered) {
            return false;
        }

        failureTriggered = true;
        return true;
    }

    public void markCompletionTriggered(String triggerId, long activeSecond) {
        if (completionTriggered) {
            return;
        }

        completionTriggered = true;
        completionTriggerId = triggerId;
        completionTriggeredAtActiveSecond = activeSecond;
    }

    private PlayerOrganCarryState playerState(UUID playerId) {
        ensureCollections();
        return players.computeIfAbsent(playerId, ignored -> new PlayerOrganCarryState());
    }

    private static boolean matches(Vector3i position, Vector3ic target) {
        return position != null
            && target != null
            && position.x() == target.x()
            && position.y() == target.y()
            && position.z() == target.z();
    }

    private void ensureCollections() {
        if (requiredOrgans == null) {
            requiredOrgans = List.copyOf(OrganType.requiredOrgans());
        }

        if (bodies == null) {
            bodies = new LinkedHashMap<>();
        }

        if (!(doorOrgans instanceof EnumMap)) {
            doorOrgans = new EnumMap<>(doorOrgans == null ? Map.of() : doorOrgans);
        }

        if (warningsSent == null) {
            warningsSent = new LinkedHashSet<>();
        }

        if (players == null) {
            players = new LinkedHashMap<>();
        }

        if (defaultLootItemId == null || defaultLootItemId.isBlank()) {
            defaultLootItemId = VisceralKeyAssets.FLESH_ITEM_ID;
        }
    }
}
