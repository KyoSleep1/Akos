package com.lynnaris.akos.minigame.visceral;

import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.joml.Vector3ic;

public final class VisceralKeyState {

    public static final int SCHEMA_VERSION = 1;

    private int schemaVersion;
    private String arenaId;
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
        state.arenaId = config.arenaConfig().arenaId();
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
        VisceralKeyState state = session.getMinigameState(VisceralKeyStateKeys.STATE, VisceralKeyState.class)
            .orElseThrow(() -> new GameLifecycleException("Missing Visceral Key session state."));
        state.validate();
        return state;
    }

    public static VisceralKeyState getOrCreate(GameSession session, VisceralKeyConfig config) {
        Optional<VisceralKeyState> persistedState = session.getMinigameState(
            VisceralKeyStateKeys.STATE,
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
        session.putMinigameState(VisceralKeyStateKeys.STATE, this);
    }

    public void validate() {
        ensureCollections();

        if (schemaVersion != SCHEMA_VERSION) {
            throw new SessionValidationException("Unsupported Visceral Key state schema: " + schemaVersion + ".");
        }

        if (arenaId == null || arenaId.isBlank()) {
            throw new SessionValidationException("Visceral Key arena id cannot be blank.");
        }

        if (!requiredOrgans.containsAll(OrganType.requiredOrgans())) {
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

    public String getArenaId() {
        return arenaId;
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
            .filter(body -> body.getBlockPosition().matches(targetBlock))
            .findFirst();
    }

    public boolean isArenaProtectedBlock(Vector3ic targetBlock, VisceralKeyArenaConfig arenaConfig) {
        return arenaConfig.doorPosition().matches(targetBlock) || findBodyAt(targetBlock).isPresent();
    }

    public boolean markBodyOpened(String bodyId, UUID playerId) {
        BodyState bodyState = bodies.get(bodyId);

        if (bodyState == null) {
            throw new SessionValidationException("Unknown Visceral Key body id '" + bodyId + "'.");
        }

        if (bodyState.isOpened()) {
            return false;
        }

        bodyState.markOpened(playerId);

        if (bodyState.getOrganType() != null) {
            playerState(playerId).recordAcquired(bodyState.getOrganType(), bodyId);
        }

        return true;
    }

    public boolean markOrganPlaced(OrganType organType, UUID playerId, long activeSecond) {
        ensureCollections();
        DoorOrganState doorOrganState = doorOrgans.get(organType);

        if (doorOrganState == null) {
            throw new SessionValidationException("Unknown Visceral Key door organ '" + organType + "'.");
        }

        if (doorOrganState.isFilled()) {
            return false;
        }

        doorOrganState.fill(playerId, activeSecond);
        playerState(playerId).recordPlaced(organType);

        if (allOrgansPlaced()) {
            doorOpened = true;
        }

        return true;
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

    public boolean markCompletionTriggered(String triggerId, long activeSecond) {
        if (completionTriggered) {
            return false;
        }

        completionTriggered = true;
        completionTriggerId = triggerId;
        completionTriggeredAtActiveSecond = activeSecond;
        return true;
    }

    private PlayerOrganCarryState playerState(UUID playerId) {
        ensureCollections();
        return players.computeIfAbsent(playerId, ignored -> new PlayerOrganCarryState());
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
