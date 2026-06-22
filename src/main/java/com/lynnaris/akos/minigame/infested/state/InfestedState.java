package com.lynnaris.akos.minigame.infested.state;

import com.lynnaris.akos.game.GameSession;
import com.lynnaris.akos.game.exception.GameLifecycleException;
import com.lynnaris.akos.game.exception.SessionValidationException;
import com.lynnaris.akos.game.player.PlayerSessionState;
import com.lynnaris.akos.minigame.infested.config.InfestedArena;
import com.lynnaris.akos.minigame.infested.config.ThreatSpawn;
import com.lynnaris.akos.minigame.infested.config.ThreatType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.joml.Vector3i;
import org.joml.Vector3ic;

public final class InfestedState {

    public static final int SCHEMA_VERSION = 1;
    public static final String KEY = "infested:state";

    public static final String OBJECTIVE_ESCAPE_FROM_SHIP = "escape_from_ship";
    public static final String OBJECTIVE_FIND_ACCESS_CARD = "find_access_card";
    public static final String OBJECTIVE_OPEN_ACCESS_DOOR = "open_access_door";
    public static final String OBJECTIVE_REACH_ZONE_TWO = "reach_zone_two";
    public static final String OBJECTIVE_FIND_ORGANS = "find_organs";
    public static final String OBJECTIVE_PLACE_ORGANS = "place_organs";
    public static final String OBJECTIVE_ESCAPE = "escape";

    private int schemaVersion;
    private UUID worldId;
    private String currentObjectiveKey;
    private boolean accessCardAcquired;
    private boolean accessDoorOpened;
    private boolean accessCardConsumed;
    private boolean zoneTwoReached;
    private boolean visceralDoorOpened;
    private boolean failureTriggered;
    private boolean completionTriggered;
    private String completionTriggerId;
    private Long completionTriggeredAtActiveSecond;
    private List<OrganType> requiredOrgans;
    private Map<String, SearchableContainerState> containers;
    private Map<String, BodyState> bodies;
    private Map<OrganType, DoorOrganState> doorOrgans;
    private Map<String, DoorClosureState> doorClosures;
    private Map<String, ThreatSpawnState> threatSpawns;
    private Set<UUID> zoneTwoPresentPlayers;
    private Set<UUID> finalPresentPlayers;

    private InfestedState() {
    }

    public static InfestedState create(GameSession session) {
        InfestedState state = new InfestedState();
        state.schemaVersion = SCHEMA_VERSION;
        state.currentObjectiveKey = OBJECTIVE_FIND_ACCESS_CARD;
        state.requiredOrgans = List.copyOf(OrganType.requiredOrgans());
        state.containers = createContainers(session.getSessionId());
        state.bodies = createBodies(session.getSessionId());
        state.doorOrgans = new EnumMap<>(OrganType.class);
        state.doorClosures = createDoorClosures(session.getSessionId());
        state.threatSpawns = createThreatSpawns(session.getTeamSession().size());
        state.zoneTwoPresentPlayers = new LinkedHashSet<>();
        state.finalPresentPlayers = new LinkedHashSet<>();

        for (OrganType organType : OrganType.requiredOrgans()) {
            state.doorOrgans.put(organType, new DoorOrganState(organType));
        }

        state.validate();
        return state;
    }

    public static InfestedState load(GameSession session) {
        InfestedState state = session.getMinigameState(KEY, InfestedState.class)
            .orElseThrow(() -> new GameLifecycleException("Missing Infested session state."));
        state.validate();
        return state;
    }

    public static InfestedState getOrCreate(GameSession session) {
        Optional<InfestedState> persistedState = session.getMinigameState(KEY, InfestedState.class);

        if (persistedState.isPresent()) {
            InfestedState state = persistedState.get();
            state.validate();
            return state;
        }

        InfestedState state = create(session);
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
            throw new SessionValidationException("Unsupported Infested state schema: " + schemaVersion + ".");
        }

        if (!new HashSet<>(requiredOrgans).containsAll(OrganType.requiredOrgans())) {
            throw new SessionValidationException("Infested state is missing required organs.");
        }

        if (containers.isEmpty()) {
            throw new SessionValidationException("Infested state must contain searchable containers.");
        }

        long cardContainers = containers.values().stream()
            .filter(SearchableContainerState::containsAccessCard)
            .count();

        if (cardContainers != 1L) {
            throw new SessionValidationException("Infested state must have exactly one Access_Card container.");
        }

        if (bodies.size() < OrganType.requiredOrgans().size()) {
            throw new SessionValidationException("Infested state must have enough bodies for required organs.");
        }

        for (OrganType organType : OrganType.requiredOrgans()) {
            if (!doorOrgans.containsKey(organType)) {
                throw new SessionValidationException("Infested door is missing organ state for " + organType + ".");
            }

            boolean organAvailable = bodies.values().stream()
                .anyMatch(body -> organType == body.getOrganType());

            if (!organAvailable) {
                throw new SessionValidationException("Infested bodies are missing " + organType + ".");
            }
        }

        if (doorClosures.isEmpty()) {
            throw new SessionValidationException("Infested state must contain door closure candidates.");
        }
    }

    public UUID getWorldId() {
        return worldId;
    }

    public void setWorldId(UUID worldId) {
        this.worldId = worldId;
    }

    public String getCurrentObjectiveKey() {
        return currentObjectiveKey;
    }

    public void setCurrentObjectiveKey(String currentObjectiveKey) {
        if (currentObjectiveKey == null || currentObjectiveKey.isBlank()) {
            return;
        }

        this.currentObjectiveKey = currentObjectiveKey;
    }

    public boolean isAccessCardAcquired() {
        return accessCardAcquired;
    }

    public void markAccessCardAcquired() {
        accessCardAcquired = true;
    }

    public boolean isAccessDoorOpened() {
        return accessDoorOpened;
    }

    public void markAccessDoorOpened() {
        accessDoorOpened = true;
        accessCardConsumed = true;
    }

    public boolean isAccessCardConsumed() {
        return accessCardConsumed;
    }

    public boolean isZoneTwoReached() {
        return zoneTwoReached;
    }

    public void markZoneTwoReached() {
        zoneTwoReached = true;
    }

    public boolean isVisceralDoorOpened() {
        return visceralDoorOpened;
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

    public Collection<SearchableContainerState> getContainers() {
        ensureCollections();
        return Collections.unmodifiableCollection(containers.values());
    }

    public Collection<BodyState> getBodies() {
        ensureCollections();
        return Collections.unmodifiableCollection(bodies.values());
    }

    public Map<OrganType, DoorOrganState> getDoorOrgans() {
        ensureCollections();
        return Collections.unmodifiableMap(doorOrgans);
    }

    public Collection<DoorClosureState> getDoorClosures() {
        ensureCollections();
        return Collections.unmodifiableCollection(doorClosures.values());
    }

    public Collection<ThreatSpawnState> getThreatSpawns() {
        ensureCollections();
        return Collections.unmodifiableCollection(threatSpawns.values());
    }

    public Collection<ThreatSpawnState> getThreatSpawnsForZone(int zone) {
        ensureCollections();
        return threatSpawns.values().stream()
            .filter(threatSpawn -> threatSpawn.getZone() == zone)
            .toList();
    }

    public Optional<SearchableContainerState> findContainerAt(Vector3ic targetBlock) {
        ensureCollections();
        return containers.values().stream()
            .filter(container -> matches(container.getBlockPosition(), targetBlock))
            .findFirst();
    }

    public Optional<BodyState> findBodyAt(Vector3ic targetBlock) {
        ensureCollections();
        return bodies.values().stream()
            .filter(body -> matches(body.getBlockPosition(), targetBlock))
            .findFirst();
    }

    public Optional<DoorClosureState> findDoorClosureAt(Vector3ic targetBlock) {
        ensureCollections();
        return doorClosures.values().stream()
            .filter(doorClosure -> matches(doorClosure.getBlockPosition(), targetBlock))
            .findFirst();
    }

    public boolean isArenaProtectedBlock(Vector3ic targetBlock) {
        return matches(InfestedArena.ACCESS_DOOR_POSITION, targetBlock)
            || matches(InfestedArena.VISCERAL_DOOR_POSITION, targetBlock)
            || findContainerAt(targetBlock).isPresent()
            || findBodyAt(targetBlock).isPresent()
            || findDoorClosureAt(targetBlock).isPresent();
    }

    public void markContainerOpened(String containerId, UUID playerId, long activeSecond) {
        SearchableContainerState containerState = containers.get(containerId);

        if (containerState == null) {
            throw new SessionValidationException("Unknown Infested container id '" + containerId + "'.");
        }

        containerState.markOpened(playerId, activeSecond);

        if (containerState.containsAccessCard()) {
            markAccessCardAcquired();
            setCurrentObjectiveKey(OBJECTIVE_OPEN_ACCESS_DOOR);
        }
    }

    public void markBodyOpened(String bodyId, UUID playerId, long activeSecond) {
        BodyState bodyState = bodies.get(bodyId);

        if (bodyState == null) {
            throw new SessionValidationException("Unknown Infested body id '" + bodyId + "'.");
        }

        bodyState.markOpened(playerId, activeSecond);

        if (bodyState.hasOrgan()) {
            setCurrentObjectiveKey(OBJECTIVE_PLACE_ORGANS);
        }
    }

    public boolean markOrganPlaced(OrganType organType, UUID playerId, long activeSecond) {
        DoorOrganState doorOrganState = doorOrgans.get(organType);

        if (doorOrganState == null) {
            throw new SessionValidationException("Unknown Infested organ '" + organType + "'.");
        }

        if (doorOrganState.isFilled()) {
            return false;
        }

        doorOrganState.fill(playerId, activeSecond);

        if (allOrgansPlaced()) {
            visceralDoorOpened = true;
            setCurrentObjectiveKey(OBJECTIVE_ESCAPE);
        } else {
            setCurrentObjectiveKey(OBJECTIVE_PLACE_ORGANS);
        }

        return true;
    }

    public int getPlacedOrganCount() {
        ensureCollections();
        return (int) doorOrgans.values().stream()
            .filter(DoorOrganState::isFilled)
            .count();
    }

    public boolean allOrgansPlaced() {
        ensureCollections();
        return OrganType.requiredOrgans().stream()
            .allMatch(organType -> doorOrgans.containsKey(organType) && doorOrgans.get(organType).isFilled());
    }

    public List<DoorClosureState> claimNextDoorClosureBatch(int count) {
        ensureCollections();

        List<DoorClosureState> claimed = new ArrayList<>();

        for (DoorClosureState doorClosureState : doorClosures.values()) {
            if (claimed.size() >= count) {
                break;
            }

            if (doorClosureState.isBlocked()) {
                continue;
            }

            doorClosureState.markBlocked();
            claimed.add(doorClosureState);
        }

        return claimed;
    }

    public void markThreatSpawned(String threatId, UUID entityUuid) {
        ThreatSpawnState threatSpawnState = threatSpawns.get(threatId);

        if (threatSpawnState == null) {
            throw new SessionValidationException("Unknown Infested threat id '" + threatId + "'.");
        }

        threatSpawnState.markSpawned(entityUuid);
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

    public void setZoneTwoPresence(UUID playerId, boolean present) {
        setPresence(zoneTwoPresentPlayers, playerId, present);
    }

    public void setFinalPresence(UUID playerId, boolean present) {
        setPresence(finalPresentPlayers, playerId, present);
    }

    public boolean areAlivePlayersPresentInZoneTwo(GameSession session) {
        return areAlivePlayersPresent(session, zoneTwoPresentPlayers);
    }

    public boolean areAlivePlayersPresentInFinal(GameSession session) {
        return areAlivePlayersPresent(session, finalPresentPlayers);
    }

    public void clearZonePresence() {
        ensureCollections();
        zoneTwoPresentPlayers.clear();
        finalPresentPlayers.clear();
    }

    private static Map<String, SearchableContainerState> createContainers(UUID sessionId) {
        Random random = deterministicRandom(sessionId, 101L);
        int totalContainers = InfestedArena.LOCKER_POSITIONS.size() + InfestedArena.CHEST_POSITIONS.size();
        int accessCardIndex = random.nextInt(totalContainers);
        int globalIndex = 0;
        Map<String, SearchableContainerState> created = new LinkedHashMap<>();

        for (int index = 0; index < InfestedArena.LOCKER_POSITIONS.size(); index++) {
            created.put(
                InfestedArena.lockerId(index),
                new SearchableContainerState(
                    InfestedArena.lockerId(index),
                    SearchableContainerType.LOCKER,
                    InfestedArena.LOCKER_POSITIONS.get(index),
                    globalIndex++ == accessCardIndex
                )
            );
        }

        for (int index = 0; index < InfestedArena.CHEST_POSITIONS.size(); index++) {
            created.put(
                InfestedArena.chestId(index),
                new SearchableContainerState(
                    InfestedArena.chestId(index),
                    SearchableContainerType.CHEST,
                    InfestedArena.CHEST_POSITIONS.get(index),
                    globalIndex++ == accessCardIndex
                )
            );
        }

        return created;
    }

    private static Map<String, BodyState> createBodies(UUID sessionId) {
        Random random = deterministicRandom(sessionId, 202L);
        List<OrganType> assignedOrgans = new ArrayList<>();
        List<Integer> organSlots = new ArrayList<>();

        for (int index = 0; index < InfestedArena.CORPSE_POSITIONS.size(); index++) {
            organSlots.add(index);
        }

        Collections.shuffle(organSlots, random);
        assignedOrgans.addAll(OrganType.requiredOrgans());
        Collections.shuffle(assignedOrgans, random);

        Map<Integer, OrganType> organBySlot = new LinkedHashMap<>();

        for (int index = 0; index < assignedOrgans.size(); index++) {
            organBySlot.put(organSlots.get(index), assignedOrgans.get(index));
        }

        Map<String, BodyState> created = new LinkedHashMap<>();

        for (int index = 0; index < InfestedArena.CORPSE_POSITIONS.size(); index++) {
            String bodyId = InfestedArena.bodyId(index);
            created.put(
                bodyId,
                new BodyState(
                    bodyId,
                    InfestedArena.CORPSE_POSITIONS.get(index),
                    (index % 4) + 1,
                    organBySlot.get(index)
                )
            );
        }

        return created;
    }

    private static Map<String, DoorClosureState> createDoorClosures(UUID sessionId) {
        Random random = deterministicRandom(sessionId, 303L);
        List<Vector3i> selectedDoorPositions = new ArrayList<>();

        for (List<Vector3i> group : InfestedArena.DOOR_CLOSURE_GROUPS) {
            selectedDoorPositions.add(group.get(random.nextInt(group.size())));
        }

        Collections.shuffle(selectedDoorPositions, random);
        Map<String, DoorClosureState> created = new LinkedHashMap<>();

        for (int index = 0; index < selectedDoorPositions.size(); index++) {
            String closureId = InfestedArena.doorClosureId(index);
            created.put(closureId, new DoorClosureState(closureId, selectedDoorPositions.get(index)));
        }

        return created;
    }

    private static Map<String, ThreatSpawnState> createThreatSpawns(int playerCount) {
        Map<String, ThreatSpawnState> created = new LinkedHashMap<>();
        addThreatSpawns(created, InfestedArena.zoneOneThreats(playerCount));
        addThreatSpawns(created, InfestedArena.zoneTwoThreats(playerCount));
        return created;
    }

    private static void addThreatSpawns(Map<String, ThreatSpawnState> target, List<ThreatSpawn> spawns) {
        int zoneOneCount = (int) target.values().stream().filter(spawn -> spawn.getZone() == 1).count();
        int zoneTwoCount = (int) target.values().stream().filter(spawn -> spawn.getZone() == 2).count();

        for (ThreatSpawn spawn : spawns) {
            int index = spawn.zone() == 1 ? zoneOneCount++ : zoneTwoCount++;
            String threatId = InfestedArena.threatId(spawn.zone(), index);
            ThreatType threatType = spawn.threatType();
            target.put(threatId, new ThreatSpawnState(
                threatId,
                threatType.entityId(),
                spawn.position(),
                spawn.zone()
            ));
        }
    }

    private static Random deterministicRandom(UUID sessionId, long salt) {
        long seed = sessionId.getMostSignificantBits() ^ sessionId.getLeastSignificantBits() ^ salt;
        return new Random(seed);
    }

    private boolean areAlivePlayersPresent(GameSession session, Set<UUID> presentPlayers) {
        ensureCollections();

        List<PlayerSessionState> alivePlayers = session.getRegisteredPlayers().stream()
            .filter(PlayerSessionState::isAlive)
            .toList();

        return !alivePlayers.isEmpty()
            && alivePlayers.stream().allMatch(player -> presentPlayers.contains(player.getPlayerId()));
    }

    private void setPresence(Set<UUID> target, UUID playerId, boolean present) {
        ensureCollections();

        if (playerId == null) {
            return;
        }

        if (present) {
            target.add(playerId);
            return;
        }

        target.remove(playerId);
    }

    private static boolean matches(Vector3ic position, Vector3ic target) {
        return position != null
            && target != null
            && position.x() == target.x()
            && position.y() == target.y()
            && position.z() == target.z();
    }

    private void ensureCollections() {
        if (currentObjectiveKey == null || currentObjectiveKey.isBlank()) {
            currentObjectiveKey = OBJECTIVE_FIND_ACCESS_CARD;
        }

        if (requiredOrgans == null) {
            requiredOrgans = List.copyOf(OrganType.requiredOrgans());
        }

        if (containers == null) {
            containers = new LinkedHashMap<>();
        }

        if (bodies == null) {
            bodies = new LinkedHashMap<>();
        }

        if (!(doorOrgans instanceof EnumMap)) {
            doorOrgans = new EnumMap<>(doorOrgans == null ? Map.of() : doorOrgans);
        }

        if (doorClosures == null) {
            doorClosures = new LinkedHashMap<>();
        }

        if (threatSpawns == null) {
            threatSpawns = new LinkedHashMap<>();
        }

        if (zoneTwoPresentPlayers == null) {
            zoneTwoPresentPlayers = new LinkedHashSet<>();
        }

        if (finalPresentPlayers == null) {
            finalPresentPlayers = new LinkedHashSet<>();
        }
    }
}
