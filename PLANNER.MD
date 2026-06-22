# AKOS Planner

## Goal

Build the jam-scope version of AKOS as a single multiplayer horror escape game.

Game id:

- `infested`

High-level flow:

1. Players wait in the Hytale-configured lobby spawn.
2. A trigger-volume queue collects eligible players.
3. When the queue contains the runtime target player count, the normal AKOS lifecycle starts.
4. Registered players are teleported to warp `first`.
5. A title overlay appears with `Escape from the Ship`.
6. Players find an `Access_Card` in a randomly chosen locker or chest.
7. A card door at `(240, 59, 202)` opens only when a player interacts with it while holding `Access_Card`.
8. A second trigger-volume queue waits for all alive registered players to gather, then teleports them to warp `second`.
9. Zone 2 spawns a second set of living corpses.
10. Players search bodies by interaction only, without knife, punching, or flesh filler loot.
11. Bodies may contain required organs or nothing useful.
12. Players place organs into the Visceral Door.
13. The Visceral Door at `(258, 61, 61)` changes visual state as organs are placed.
14. Placing organs increases difficulty by closing selected doors.
15. The session completes through trigger-volume tooling after the final objective is solved.

Reference: `CONCEPT.MD`

## Scope Rules

### Keep

- Existing `GameManager`, `GameSession`, lifecycle, recovery, storage, match history, ranking, and debug systems.
- Existing utility classes where possible.
- Existing trigger/progression pattern.
- Existing active-time tracking.
- Existing multiplayer registration model for 1 to 4 players.
- Existing Hytale lobby spawn. AKOS must not set or override lobby spawn.
- Existing Hytale world spawn for dead players. When a player dies, they return to the Hytale-configured spawn.
- Lobby HUD support. While players are in the lobby, the HUD should show their previous run time on the last line.

### Cut Or Replace

- No separate six-minigame anthology.
- No knife requirement for body searching.
- No punching/right-click cut loop for bodies.
- No `Flesh` filler reward.
- No time-remaining objective.
- No Hytale title spam for ordinary feedback.
- No spawning or configuring the lobby spawn point.

## Player Restrictions

### Jump Blocking

- Players must not be able to jump during active gameplay.
- Running is allowed.
- Movement systems should not slow players unless a later mechanic explicitly asks for it.
- Jump blocking applies only to registered active players.
- Jump blocking should apply through the smallest reliable Hytale movement/input hook available.

Implementation notes:

- Add a player movement/jump guard system if Hytale exposes a jump or movement event.
- If there is no direct jump event, use the closest available player capability/status API.
- Keep this isolated from sprint/running logic.
- Do not block jump for queued, lobby, dead, or non-participating players.

## Lobby And Queue Flow

### Lobby Spawn

- Players spawn in the lobby through the already configured Hytale spawn.
- AKOS does not set, create, or modify the lobby spawn.
- Dead players return to that Hytale-configured spawn.
- While in the lobby, the HUD last line should display the player's previous time.

### Start Queue Trigger

There will be a trigger volume in the lobby zone that queues players for the game.

Behavior:

- Players entering the queue trigger are marked as queued.
- The intended group size is provided by a runtime variable.
- The game must not start until the queued player count matches that runtime target count.
- The runtime target count must be validated against the supported `1` to `4` player range.
- Once the queue is complete, the queued players become the registered players for the session.
- The normal `GameManager` lifecycle starts after the queue is complete.
- Registered players are teleported to warp `first`.
- After teleporting, show a title overlay for the main objective.

Important death rule:

- If a registered player dies and returns to lobby spawn, they cannot use the queue trigger to re-enter the active game.
- Dead registered players must wait until the active game finishes.
- Non-registered players must not be added to an already running session.

Implementation notes:

- Add a queue/progression API for trigger volume tooling instead of putting lifecycle logic inside the trigger.
- Queue state must clear when the game starts, fails, completes, or is reset.
- Queue state should not be persisted as active game state unless needed for crash recovery before the game starts.

### Zone 1 To Zone 2 Trigger

After the access-card door opens, a trigger volume lets players advance to zone 2.

Behavior:

- All alive registered players must be inside the zone 2 transition trigger.
- When all alive registered players are inside, teleport them to warp `second`.
- Spawn the zone 2 living corpses after or during the zone 2 transition.
- Dead registered players do not get teleported back into the game.

## Lifecycle

### Start

- Start only through the queue trigger flow unless using debug/admin commands.
- On session creation, generate deterministic random assignments from `session.getSessionId()`.
- Store all chosen random results in minigame state.
- Teleport registered players to warp `first`.
- Start active-time tracking through the existing lifecycle.
- Show the approved title overlay.
- Activate the objective HUD for every registered player.
- Spawn zone 1 threats based on registered player count.

### Death

- When a registered player dies, mark them dead in session state.
- Let the player return to the Hytale-configured spawn.
- Do not teleport dead players back to game warps.
- Do not let dead registered players re-enter via lobby queue while the active session is running.
- If all registered players are dead, complete the session as failed.

### Win

- The final win should route through the existing completion API.
- The final escape trigger id is `final`.
- The final escape trigger requires all alive registered players to be inside the trigger zone.
- Match history and rankings should still be written.
- Notify the final active time through the approved completion notification path.
- Clear the objective HUD after cleanup.

### Stop Or Reset

- Remove game items from registered players where appropriate.
- Reset or restore changed blocks.
- Despawn or clear tracked living corpses.
- Clear queue and transition-zone membership.
- Clear objective HUD.

## HUD And Objective API

### Objective HUD

There will be one global objective HUD active for all registered players.

Purpose:

- Display current objective information.
- Display elapsed active time on the last line of the HUD.
- Avoid using title notifications for ordinary feedback.

Simple API shape:

```text
ObjectiveHudApi
  setObjective(objectiveKey)
  clearObjective()
  showForSession(session)
  hideForSession(session)
  refresh(session)
```

Rules:

- Objective is global for the whole team.
- Objective text must come from an approved text table.
- Objective changes should save or be reconstructable from persisted game state.
- The active-time tracker is the source of truth for the displayed timer.
- The timer counts up as elapsed active session time.
- The elapsed time must always be rendered as the last line of the HUD.
- In the lobby, the HUD last line shows the player's previous run time instead of active elapsed time.
- The timer stops when the game is finished or when all registered players die.
- No time-remaining display.

### Objective Events

Objective keys to support:

- `escape_from_ship`
- `find_access_card`
- `open_access_door`
- `reach_zone_two`
- `find_organs`
- `place_organs`
- `escape`

Text policy:

- Do not invent player-facing text in implementation.
- Use only approved strings.

Approved text from the current design:

- Main objective title: `Escape from the Ship`
- Main objective title subtitle: `Escape as fast as possible`
- Access-card door rejection: `You need an Access Card to access this zone`.
- Empty container search result: `You couldn't find anything useful`.
- Empty body search result: `You couldn't find anything useful`.
- HUD `escape_from_ship`: `Objective: Escape from the ship`
- HUD `find_access_card`: `Objective: Find an Access Card`
- HUD `open_access_door`: `Objective: Open the locked door`
- HUD `reach_zone_two`: `Objective: Reach the next zone`
- HUD `find_organs`: `Objective: Find the required organs`
- HUD `place_organs`: `Feed the Visceral Door with organs`
- HUD `escape`: `Objective: Reach the escape zone`
- Completion: `Escaped in {time}`
- Failure: `Everyone died after {time}`

## Shared Technical Rules

- Use existing utilities before adding new lower-level logic.
- Use `GameBlockUtil` for block changes and validation where applicable.
- Use `GameItemUtil` for item validation.
- Use `GameInventoryUtil` for held-item and inventory access.
- Use `GamePlayerUtil` for registered-player iteration and player messaging.
- Use `GameTeleportUtil` and `GameWarpUtil` for warp/spawn teleporting.
- Use `GameWorldUtil` for world lookup.
- Use `WorldRestoreTarget` or existing tracked state for changed blocks/entities.
- Store deterministic game data in `GameSession.putMinigameState(...)`.
- Do not store live Hytale references in persisted state.
- Save after every objective mutation.

## Minigame State

Suggested state key:

- `infested:state`

Suggested DTO shape:

```text
InfestedShipState
  schemaVersion: int
  worldId: UUID?
  currentZone: int
  objectiveKey: String
  failureTriggered: boolean
  completionTriggered: boolean
  completionTriggerId: String?
  completionTriggeredAtActiveSecond: long?
  accessCardContainerId: String
  accessCardFound: boolean
  accessCardFoundBy: UUID?
  accessCardConsumed: boolean
  accessDoorOpened: boolean
  zoneTwoReached: boolean
  bodies: Map<String, BodyState>
  organDoor: OrganDoorState
  closedDoorCandidates: List<Vector3i>
  closedDoorState: Map<String, DoorClosureState>
  containers: Map<String, ContainerSearchState>
  spawnedThreats: Map<String, ThreatState>
  players: Map<UUID, PlayerRunState>
```

Container state:

```text
ContainerSearchState
  containerId: String
  containerType: LOCKER | CHEST
  blockPosition: Vector3i
  closedBlockId: String
  openBlockId: String
  searched: boolean
  searchedBy: UUID?
  containsAccessCard: boolean
```

Body state:

```text
BodyState
  bodyId: String
  blockPosition: Vector3i
  opened: boolean
  searchedBy: UUID?
  organType: OrganType?
  lootItemId: String?
```

Organ door state:

```text
OrganDoorState
  position: Vector3i
  placedOrgans: Map<OrganType, DoorOrganState>
  visualStage: int
  opened: boolean
```

Threat state:

```text
ThreatState
  threatId: String
  entityId: UUID?
  type: NORMAL | FAST | SLOW
  zone: int
  spawnPosition: Vector3i
  spawned: boolean
  alive: boolean
```

## Assets And Block Ids

Items:

- `Access_Card`
- `Brain`
- `Heart`
- `Lungs`
- `Stomach`

Containers:

- closed locker block id: `Locker`
- open locker block id: `Locker_Open`
- closed chest block id: `Chest`
- open chest block id: `Chest_Open`

Threat entities:

- `Living_Corpse_Normal`
- `Living_Corpse_Fast`
- `Living_Corpse_Slow`

Doors:

- access door position: `(240, 59, 202)`
- access door is a standard door; use existing door/block utility behavior to open it
- access door opening should use `GameBlockUtil.setPlacedBlockState(...)` or a small wrapper around it
- Visceral Door position: `(258, 61, 61)`
- Visceral Door block id: `Visceral_Door`
- Visceral Door visual stages are states on `Visceral_Door`

Warps:

- zone 1 warp: `first`
- zone 2 warp: `second`

## Containers

### Locker Coordinates

```text
(213, 59, 191)
(214, 59, 210)
(216, 59, 221)
(210, 59, 226)
(218, 59, 231)
(241, 59, 228)
(220, 59, 173)
(262, 59, 217)
(220, 59, 225)
```

### Chest Coordinates

```text
(216, 58, 202)
(213, 58, 191)
(223, 58, 186)
(217, 58, 180)
(274, 58, 208)
(264, 58, 230)
(219, 58, 214)
(225, 58, 223)
(231, 58, 212)
(246, 58, 185)
```

### Container Generation

- AKOS summons or places lockers and chests at the configured positions.
- A single container is chosen randomly to contain `Access_Card`.
- The random choice must be persisted.
- Exactly one access card must be obtainable.
- Search interactions use the Hytale interact system.
- When searched, the block changes to its open block id.
- Searched containers cannot be searched again.
- If a searched container does not contain the access card, send exactly: `You couldn't find anything useful`.

### Access Card Door

Position:

- `(240, 59, 202)`

Behavior:

- Player must interact with the door while holding `Access_Card`.
- If the held item is not `Access_Card`, send exactly: `You need an Access Card to access this zone`.
- If the held item is `Access_Card`, open the door.
- The player holding the actual `Access_Card` item must be the one who opens the door.
- Opening the door consumes one `Access_Card`.
- On open, update the global objective.
- Persist `accessDoorOpened=true`.
- Persist `accessCardConsumed=true`.
- Save immediately.

Implementation note:

- Treat this as a standard Hytale door interaction. Prefer an existing utility/helper for opening the door at this position instead of hardcoding a custom block id.

## Threats

Threat entity base:

- `Living_Corpse`

Typed entity ids:

- `Living_Corpse_Normal`
- `Living_Corpse_Fast`
- `Living_Corpse_Slow`

Spawn set is selected by registered player count.

### Zone 1 Threats For 1-2 Players

```text
(212, 59, 225) Normal
(257, 59, 212) Fast
```

### Zone 2 Threats For 1-2 Players

```text
(235, 62, 90) Fast
(278, 65, 76) Normal
(274, 58, 32) Fast
(219, 61, 29) Slow
```

### Zone 1 Threats For 3-4 Players

```text
(212, 59, 225) Fast
(245, 59, 180) Normal
(257, 59, 212) Normal
(221, 59, 187) Slow
```

### Zone 2 Threats For 3-4 Players

```text
(235, 62, 90) Fast
(278, 65, 76) Normal
(274, 58, 32) Fast
(219, 61, 29) Slow
(242, 65, 4) Normal
(305, 62, 47) Slow
```

Threat rules:

- Spawn zone 1 threats when the game starts at warp `first`.
- Spawn zone 2 threats when players transition to warp `second`.
- Track spawned entities so restart and cleanup do not duplicate them.
- Despawn or clear living corpses on stop/reset.

## Body And Organ System

### Body Interaction

Rules:

- Bodies are interacted with through the Hytale interact system.
- No knife is required.
- No punching is required.
- No right-click hold/cut loop is required.
- A body can only be searched once.
- A searched body either gives a required organ or gives nothing useful.
- `Flesh` should be removed from this loop.
- If the body gives no organ, send exactly: `You couldn't find anything useful`.
- Persist body opened state before granting loot.
- Save after every body interaction that changes state.

### Body Coordinates

```text
(237, 61, 94)
(238, 61, 87)
(233, 61, 98)
(238, 61, 108)
(244, 61, 108)
(250, 61, 108)
(255, 61, 109)
(263, 61, 104)
(267, 61, 101)
(273, 61, 104)
(276, 61, 108)
(263, 61, 116)
(264, 62, 110)
(282, 61, 106)
(285, 64, 95)
(277, 64, 91)
(279, 64, 78)
(288, 64, 78)
(291, 64, 69)
(295, 65, 79)
(301, 64, 79)
(282, 61, 56)
(296, 60, 47)
(300, 60, 56)
(304, 61, 47)
(299, 60, 31)
(288, 60, 32)
(286, 57, 18)
(271, 58, 12)
(273, 57, 24)
(275, 57, 34)
(259, 61, 30)
(245, 61, 23)
(236, 61, 29)
(248, 61, 40)
(260, 61, 44)
(274, 60, 46)
(236, 61, 18)
(228, 59, 11)
(226, 59, 4)
(223, 59, 13)
(219, 60, 26)
(207, 60, 29)
(200, 60, 42)
(198, 60, 57)
(207, 61, 65)
(204, 61, 77)
(221, 61, 78)
(217, 61, 67)
(218, 60, 51)
(225, 61, 86)
(218, 61, 98)
(208, 61, 100)
(205, 61, 89)
(266, 61, 91)
(266, 64, 78)
(217, 60, 38)
(245, 64, 6)
```

Body block ids:

- closed body block id: `Corpse`
- open body block id: `Corpse_Open`

### Organ Loot

Rules:

- Required organs must always be obtainable.
- Required organ item ids are `Brain`, `Heart`, `Lungs`, and `Stomach`.
- Required organ count is `4`.
- Random organ assignment must be generated once from `session.getSessionId()`.
- Restore must not reroll organ locations.
- Inventory is not the source of truth for objective progress.

### Visceral Door

Door position:

- `(258, 61, 61)`

Rules:

- Players place required organs into this door.
- Only correct required organs count.
- Door progress is persisted in `InfestedShipState`.
- Each successful organ placement updates the door visual stage.
- Stages should correspond to organ count: `1`, `2`, `3`, `4`.
- `Visceral_Door` is the base block id.
- The organ progress visuals are states on `Visceral_Door`.
- The intended state naming follows `Visceral_Door_NUMBER`.
- Initial visual state is the base `Visceral_Door` state before any organ is placed.
- After every organ placement, save the session and update the HUD objective if needed.
- When the required organ condition is complete, the final route can be completed by trigger volume.

## Random Door Closure System

Purpose:

- Make zone 2 harder each time players progress through the organ objective.
- Avoid closing every door in the same room or accidentally sealing an entire room.

Design note:

```text
The doors that close during the organ objective should be randomized, but the randomization must avoid sealing an entire room by accident.

The map has several groups of nearby doors. At session start, choose one door coordinate from each group and combine those chosen coordinates into a single closure candidate list.

When organs are placed into the Visceral Door, close doors from that candidate list. This makes the game harder over time while keeping at least part of every grouped area accessible.
```

### Door Groups

Group A:

```text
(216, 60, 49)
(211, 60, 55)
(206, 60, 49)
(210, 60, 44)
```

Group B:

```text
(245, 64, 10)
(250, 62, 16)
(246, 62, 20)
(240, 62, 17)
```

Group C:

```text
(284, 61, 53)
(278, 60, 48)
(285, 60, 42)
(288, 60, 47)
```

Group D:

```text
(250, 61, 85)
(261, 61, 86)
(256, 61, 92)
```

Group E:

```text
(216, 61, 92)
(212, 61, 88)
(217, 61, 82)
(223, 61, 89)
```

### Closure Algorithm

- At session creation, choose one coordinate from each group.
- Combine those chosen coordinates into a single closure candidate list.
- Persist the chosen list.
- Each group contributes only one coordinate for the whole session.
- On each organ placement, close up to `4` remaining candidate doors from the persisted candidate list.
- If fewer than `4` candidate doors remain, close every remaining candidate.
- With 5 groups, this means the first organ placement can close 4 doors and the next organ placement can close the final remaining candidate.
- Closed random doors are door blocks set to the `Blocked` state.
- Use restore targets for every door that can be changed.
- Save after closing doors.

## Trigger Volume API

The trigger volume tooling needs game-facing entry points.

Suggested API shape:

```text
InfestedShipTriggerApi
  enterStartQueue(playerId, "queue")
  leaveStartQueue(playerId, "queue")
  enterZoneTransition(playerId, "zone_2")
  leaveZoneTransition(playerId, "zone_2")
  enterFinalEscape(playerId, "final")
  leaveFinalEscape(playerId, "final")
```

Rules:

- Trigger callbacks should not directly mutate lifecycle state.
- Trigger callbacks should call APIs that validate current lifecycle and minigame state.
- Trigger membership should be based on alive registered players once the game is running.
- `queue` starts the game once the runtime target player count is met.
- `zone_2` teleports all alive registered players to warp `second` once every alive registered player is inside.
- `final` completes the game once every alive registered player is inside.
- Completion should route through `GameManager.complete(...)`.

## Implementation Phases

### Phase 1: Registration And Naming

- [ ] Register `infested`.
- [ ] Keep temporary compatibility with existing restored sessions if any still use `visceral_key` while migration is in progress.
- [ ] Remove user-facing `Visceral Key` wording from runtime.
- [ ] Keep package rename optional until the game compiles and plays end to end.
- [ ] When the `infested` conversion is complete, remove the old `visceral_key` game registration and any obsolete game-specific code.

### Phase 2: Queue And Lifecycle

- [ ] Add trigger-volume queue API.
- [ ] Track lobby queue membership.
- [ ] Read the runtime target player count.
- [ ] Start the normal `GameManager` lifecycle when queued players match the runtime target count.
- [ ] Register queued players as session participants.
- [ ] Teleport registered players to warp `first`.
- [ ] Show title overlay `Escape from the Ship` with an approved subtitle.
- [ ] Prevent dead registered players from re-entering through lobby queue.

### Phase 3: Player Rules

- [ ] Add jump blocking during active gameplay.
- [ ] Keep running enabled.
- [ ] On death, mark player dead and let them return to configured Hytale spawn.
- [ ] Fail the session when all registered players are dead.

### Phase 4: HUD And Objectives

- [ ] Add simple global objective HUD API.
- [ ] Render the current objective for all registered players.
- [ ] Render elapsed active time as the last line of the HUD.
- [ ] Render previous run time as the last line of the HUD while players are in the lobby.
- [ ] Remove time-remaining display.
- [ ] Update objective after access door interaction.
- [ ] Use only approved text strings.

### Phase 5: Containers And Access Card

- [ ] Place lockers and chests at configured coordinates.
- [ ] Randomly choose exactly one locker/chest to contain `Access_Card`.
- [ ] Persist the chosen container.
- [ ] Handle container interaction with Hytale interact system.
- [ ] Open searched container block.
- [ ] Give `Access_Card` if the searched container contains it.
- [ ] Send approved empty-container feedback for empty containers.
- [ ] Save after each container search.

### Phase 6: Access Door And Zone Transition

- [ ] Add access door interaction at `(240, 59, 202)`.
- [ ] Require held `Access_Card`.
- [ ] Send approved rejection text if the card is missing.
- [ ] Open the door if the card is present.
- [ ] Consume one `Access_Card` when the door opens.
- [ ] Update global objective.
- [ ] Persist opened door state.
- [ ] Wait for all alive registered players in the zone transition trigger.
- [ ] Teleport them to warp `second`.

### Phase 7: Threat Spawning

- [ ] Select 1-2 or 3-4 player threat sets from registered player count.
- [ ] Spawn zone 1 living corpses on game start.
- [ ] Spawn zone 2 living corpses after transition to warp `second`.
- [ ] Use typed ids for normal, fast, and slow living corpses.
- [ ] Track spawned entities.
- [ ] Cleanup spawned entities on stop/reset.

### Phase 8: Body And Organ Search

- [ ] Remove knife requirement.
- [ ] Remove punch/right-click body opening.
- [ ] Remove `Flesh` loot.
- [ ] Use interaction system for bodies.
- [ ] Randomly assign required organs to bodies.
- [ ] Persist body assignments.
- [ ] Give organ item when a body contains one.
- [ ] Send approved empty-body feedback when it contains nothing useful.
- [ ] Save after every searched body.

### Phase 9: Visceral Door And Door Closure

- [ ] Move Visceral Door interaction to `(258, 61, 61)`.
- [ ] Place organs through interaction.
- [ ] Update door visual state by organ count.
- [ ] Randomize door closure candidates from groups A-E.
- [ ] Close doors as organs are placed using the confirmed grouped closure algorithm.
- [ ] Persist all door closure state.
- [ ] Restore changed doors after restart.

### Phase 10: Completion And Cleanup

- [ ] Complete through trigger volume id `final` after final objective.
- [ ] Require all alive registered players to be inside `final`.
- [ ] Notify final active time through approved completion text/path.
- [ ] Record match history and rankings.
- [ ] Remove game items.
- [ ] Reset changed blocks.
- [ ] Clear threats.
- [ ] Clear HUD.
- [ ] Run `./gradlew build`.

## Verification Checklist

- [ ] Game starts only through complete queue.
- [ ] Registered players teleport to `first`.
- [ ] Title overlay `Escape from the Ship` appears at start.
- [ ] Lobby HUD shows the player's previous run time as the last line.
- [ ] Jump is blocked while running still works.
- [ ] Death returns player to configured Hytale spawn.
- [ ] Dead players cannot re-enter active game through queue.
- [ ] HUD shows objective and elapsed active timer.
- [ ] Exactly one container has `Access_Card`.
- [ ] Empty containers use approved feedback.
- [ ] Door at `(240, 59, 202)` requires `Access_Card`.
- [ ] Zone transition waits for all alive registered players.
- [ ] Zone transition teleports to `second`.
- [ ] Correct living corpse sets spawn for 1-2 and 3-4 players.
- [ ] Bodies no longer require knife or punching.
- [ ] Bodies no longer give `Flesh`.
- [ ] Empty bodies use approved feedback.
- [ ] Visceral Door at `(258, 61, 61)` updates stages as organs are placed.
- [ ] Random door closures follow confirmed design.
- [ ] Restart restore does not reroll card, organs, threats, or door closures.
- [ ] Stop/reset restores changed blocks and clears spawned entities.
- [ ] Build passes.
