# AKOS Planner

## Goal

Build a reusable minigame framework for AKOS that allows the project to run one active game session at a time, while keeping game-specific logic self-contained and driven through a central `GameManager`.

The first implementation pass should focus on the framework only, not on fully building every minigame.

Reference: CONCEPT.MD

## Confirmed Decisions

- Only one game can be active at a time.
- `GameManager.start(gameId)` must fail if a game is already starting, running, stopping, or otherwise not fully finished.
- Lifecycle states are required for HUD and flow control.
- Games support `1` to `4` players.
- Starting a game with more than `4` players must fail.
- Only the players registered at the start of the session may participate in that session.
- Players outside the registered session roster must be rejected from joining and disconnected with a clear reason such as "match full" or "match already in progress".
- Disconnecting players should be represented by a persistent fake body / proxy state in the world.
- Rejoining players should be resynced into their saved session state instead of being treated as new participants.
- Time tracking must count only active gameplay, not transitions, setup, cinematics, or intermissions.
- Time tracking is stored per team/session. Solo play is treated as a one-player team.
- Previous match history must remain available after a session ends.
- Rankings must be classified by team-size category: `1`, `2`, `3`, and `4` players.
- Persistence must save full session state, including entities, world-related state, timers, and minigame-specific data.
- A crashed or restarted server should be able to restore the active session from saved state.
- Persistence must use a provider abstraction with `JSON` and `MySQL` implementations.
- Default persistence provider should be `JSON`.
- Minigames should be registered in code.
- Shared rules belong in the framework, while minigame-specific behavior stays inside each self-contained game class.
- Admin/debug tooling is required for resetting, recovering, and inspecting game state.

## Framework Shape

### Core Principles

1. `GameManager` is the orchestration entrypoint.
2. Each minigame owns its own logic and internal rules.
3. Shared behavior belongs in reusable framework classes and utilities.
4. Session state must be recoverable after disconnects and server restarts.
5. Framework code should be strict about lifecycle correctness and player registration.

### Main Responsibilities

#### `GameManager`

Responsible for:

- Starting and stopping minigames.
- Enforcing that only one session exists at a time.
- Enforcing lifecycle transitions.
- Enforcing the `1` to `4` player limit.
- Creating and restoring the active `GameSession`.
- Routing join/leave/reconnect flow to the active session.
- Coordinating persistence saves and recovery.
- Throwing clear exceptions or returning explicit failure results on invalid operations.

Suggested public API:

- `GameManager.start(gameId)`
- `GameManager.stop()`
- `GameManager.getCurrentSession()`
- `GameManager.getCurrentState()`
- `GameManager.isRunning()`
- `GameManager.restoreActiveSession()`

#### `GameLifecycleState`

Initial lifecycle set:

- `IDLE`
- `WAITING`
- `STARTING`
- `RUNNING`
- `STOPPING`
- `FINISHED`
- `RESTORING`

These states should drive:

- HUD visibility and text
- command availability
- save/resume behavior
- timer activation rules

#### `AbstractMinigame`

Each minigame should extend a shared base class, likely `AbstractMinigame`, with hooks such as:

- `onRegister()`
- `onSessionCreate()`
- `onStart()`
- `onStop()`
- `onRestore()`
- `onTick()`
- `onPlayerDisconnect()`
- `onPlayerReconnect()`
- `onPlayerDeath()`
- `onSessionComplete()`

This base should support future expansion without breaking all minigames.

#### `GameSession`

Represents the single active run of a minigame and should contain:

- session id
- minigame id
- lifecycle state
- registered team members
- current alive/dead/disconnected state per player
- timer data
- scoreboard/HUD state
- saved minigame-specific state
- spawned entities and tracked proxies
- arena/world snapshot references

#### `TeamSession`

Even in solo mode, the framework should treat the run as a team session to simplify:

- timing
- win/loss evaluation
- persistence
- reconnect handling

#### `PlayerSessionState`

Should track:

- unique player identity
- whether the player is registered for the current session
- online/offline state
- alive/dead state
- reconnect eligibility
- restored inventory/loadout state
- position or spawn restoration data
- fake-body/proxy entity reference

## Persistence Design

### Provider Abstraction

Create a storage contract, for example:

- `StorageProvider`
- `JsonStorageProvider`
- `MySqlStorageProvider`

The selected provider should come from config.

### Data To Persist

Persist at minimum:

- active session metadata
- lifecycle state
- registered players
- per-player alive/disconnected state
- game clock and accumulated active time
- minigame-specific state blob
- tracked entities and their serialized state
- arena/object state needed for restoration
- fake body/proxy state

### Save Strategy

The framework should support:

- save on game start
- save on important lifecycle transitions
- save on disconnect/reconnect/death
- periodic autosave while running
- save before shutdown when possible
- restore on startup if an interrupted session exists

## Timing Design

The time system should track only active gameplay time.

It should not count:

- pre-game waiting
- intro transitions
- cinematics
- intermission between games
- post-game cleanup

Recommended tracked values:

- current session active time
- total accumulated team playtime across all sessions
- run history entries
- best completion times per minigame
- rankings grouped by team-size category: `1p`, `2p`, `3p`, `4p`

## Match History and Rankings

The framework should keep previous match data available after each run ends.

At minimum, match history should store:

- session id
- minigame id
- team identity
- team size category
- participating players
- completion result
- active gameplay time
- timestamp

Rankings should be queryable per minigame and split by category:

- solo teams
- 2-player teams
- 3-player teams
- 4-player teams

This makes it possible to compare runs fairly without mixing solo times with full-team runs.

## Player Disconnect / Reconnect Rules

When a registered player disconnects during a session:

- they remain part of the session
- the framework must keep their state under system control
- a fake body or proxy entity is created or maintained in-world
- if the proxy dies, the player is considered dead
- if the session timer expires before they return, they are considered dead if the game rules require it

When the player rejoins:

- they are not treated as a new participant
- they are resynced from saved session state
- control returns to them if they are still alive and eligible
- the proxy should be removed or merged cleanly

New players who were not registered at session start must not join the active session.

If they attempt to join:

- they should be rejected immediately
- they should receive a clear disconnect reason
- the reason should distinguish between "match full" and "match already started / you are not part of this session" if needed

## Commands and Debug Tooling

Create AKOS commands early so the framework is testable.

### Player/Admin Commands

- `/game start <id>`
- `/game stop`
- `/game status`
- `/game reload`

### Debug Commands

- `/akos debug reset-session`
- `/akos debug reset-world`
- `/akos debug save-now`
- `/akos debug restore`
- `/akos debug list-games`
- `/akos debug inspect-session`
- `/akos debug register-save-target`

Debug commands should make it possible to recover from bad states without requiring code changes.

## Suggested Package Direction

Suggested initial structure:

```text
com.lynnaris.akos
  |- game
  |   |- GameManager
  |   |- GameSession
  |   |- GameLifecycleState
  |   |- registry
  |   |- timer
  |   |- team
  |   |- player
  |   |- persistence
  |   |- exception
  |   |- debug
  |   \- util
  |- minigame
  |   |- AbstractMinigame
  |   |- MinigameDefinition
  |   \- impl
  |- command
  |- listener
  \- config
```

## Minigame Fit Notes

The framework must be able to support:

- objective-based games
- elimination-based games
- survival timers
- extraction/escape outcomes
- shared team progression
- per-minigame entity tracking
- per-minigame arena state

This matches the current concept list:

- `Visceral Key`
- `Mechanical Blackout`
- `Trap Visor`
- `Protect the Door`
- `Stealth`
- `Escape`

These should stay thin at first and consume the framework, not define it.

## Project Checklist

### Phase 1: Core Contracts

- [x] Define the high-level package structure.
- [x] Create `GameLifecycleState`.
- [x] Create `GameManager` skeleton and lifecycle rules.
- [x] Create `AbstractMinigame`.
- [x] Create base exceptions or result types for invalid lifecycle calls.
- [x] Create a minigame registry contract.

### Phase 2: Session Model

- [x] Create `GameSession`.
- [x] Create `TeamSession`.
- [x] Create `PlayerSessionState`.
- [x] Add registered-player validation.
- [x] Add max-player validation for `1` to `4`.
- [x] Define alive/dead/disconnected state flow.

### Phase 3: Timing System

- [x] Create an active-time tracker that only runs during `RUNNING`.
- [x] Separate active gameplay time from transition time.
- [x] Store accumulated team/session time.
- [x] Define run history persistence shape.
- [x] Define ranking storage grouped by `1p`, `2p`, `3p`, and `4p`.

### Phase 4: Persistence

- [x] Create `StorageProvider`.
- [x] Implement `JsonStorageProvider`.
- [x] Define the `MySqlStorageProvider` contract and config path.
- [x] Add config-based provider selection.
- [x] Add session save/load support.
- [x] Add crash recovery bootstrap on plugin start.

### Phase 5: Player Recovery

- [x] Implement disconnect handling.
- [x] Implement fake body/proxy tracking.
- [x] Implement reconnect sync flow.
- [x] Block non-registered players from joining active sessions.
- [x] Disconnect rejected players with a clear reason.
- [x] Handle death and timeout outcomes for disconnected players.

### Phase 6: World and Entity State

- [x] Define tracked entity serialization.
- [x] Define arena/world restoration contracts.
- [x] Allow minigames to register stateful objects/entities for saving.
- [x] Restore tracked entities and minigame state after restart.

### Phase 7: Commands and Debugging

- [x] Add `/game start <id>`.
- [x] Add `/game stop`.
- [x] Add `/game status`.
- [x] Add `/game reload`.
- [x] Add AKOS debug/reset/recovery commands.

### Phase 8: Framework Hardening

- [x] Add logging around lifecycle transitions.
- [x] Add guardrails against invalid double start/stop.
- [x] Add validation for restore edge cases.
- [x] Validate session flow and persistence behavior with build-safe checks for the Hytale mod runtime.

### Phase 9: Match History and Ranking Features

- [x] Save completed match history after each run.
- [x] Expose ranking queries by minigame and team-size category.
- [x] Validate that restored sessions do not corrupt history or rankings.

### Phase 10: Game 1 - `Visceral Key`

Concept summary from `CONCEPT.MD`:

- Players spawn in a central spaceship room.
- A massive flesh-fused door blocks the path forward.
- Players must find the required organs by cutting open corpses with a knife.
- Correct organs must be placed into matching cavities in the flesh door.
- When every required organ is inserted, the door opens; room completion is driven by a trigger volume after the team proceeds.
- The team has `3` minutes of active gameplay time.
- If the timer expires, the monster destroys the section and all registered players die.

First playable defaults:

- Game id: `visceral_key`.
- Spawn warp: `first`.
- Knife item id: `Knife`.
- Corpse prefab id/path: `Corpse`.
- Default corpse loot item id: `Flesh`.
- Required organ item ids: `Brain`, `Heart`, `Lungs`, `Liver`.
- Door block id: `Visceral_Door`.
- Door block position: `(139, 55, -2)`.
- Door open state: `OpenDoorOut`.
- Time limit: `180` active seconds.
- Players: online players currently in `GameMode.Adventure`; creative-mode players are excluded.
- Corpse count: `51` fixed corpse prefab placements.
- Corpse loot generation: every run must guarantee exactly one `Brain`, one `Heart`, one `Lungs`, and one `Liver`.
- Organ corpse assignment: choose four distinct corpse positions randomly at session creation, one per required organ.
- Non-organ corpse assignment: every remaining corpse yields `Flesh`.
- Duplicate required organs are not generated.
- Door-open condition: every required organ has been inserted into the visceral keys door.
- Completion condition: a trigger volume calls the generic AKOS completion API after players proceed.
- Failure condition: timeout or every registered player is dead.
- Failure behavior: actually kill the registered player entities.

Technical reference decisions:

- Use the existing `GameManager`, `GameSession`, `AbstractMinigame`, `MinigameRegistry`, active-time tracking, match history, rankings, player recovery, and persistence systems.
- Register the minigame in code before `GameManager.init()` so restored `visceral_key` sessions can resolve their saved minigame id.
- Add a plugin-owned tick service because `GameManager.tick()` already exists, but nothing currently schedules it.
- Store deterministic minigame state in `GameSession.putMinigameState(...)`; do not store live Hytale refs in persisted state.
- Use ECS `UseBlockEvent.Pre` for corpse and visceral keys door interactions. `PlayerInteractEvent` exists locally but is documented as deprecated.
- Use `ItemStack` and `ItemContainer` APIs for organ items, knife items, inventory add/remove, and held-item checks.
- Use `World.execute(...)` for world/entity mutations.
- Use `SoundUtil`, `ParticleUtil`, and `EventTitleUtil` for feedback.
- Use `DeathSystems.OnDeathSystem` or the available death component flow to detect player death.
- Use `WorldRestoreTarget` or tracked state for every corpse, door, and arena block changed during gameplay.
- Use named warps as the spawn contract for minigames, based on game order: `first`, `second`, `third`, and so on. For Game 1, the room entry warp is `first`.
- Returning players to the main lobby should send them to the normal Hytale spawn.
- Do not create or manage assets in AKOS implementation. Asset ids come from `AkosAssets` and should be consumed as simple ids.
- Door opening should set the existing door block state to `OpenDoorOut`. Hytale's medium temple door assets expose states such as `CloseDoorIn`, `CloseDoorOut`, `OpenDoorIn`, and `OpenDoorOut`.
- Completion, transitions, and similar spatial progression events should be triggered by trigger volume tooling, not by the door/object interaction itself.
- Add a small game-agnostic API so trigger volume tooling can complete or otherwise advance the active minigame without duplicating lifecycle logic.
- External docs checked: `hytalemodding.dev` interaction reference, events, inventory management, playing sounds, prefabs, and player death event.
- Documentation references:
  - https://hytalemodding.dev/en/docs/server/interaction-reference
  - https://hytalemodding.dev/en/docs/guides/plugin/inventory-management
  - https://hytalemodding.dev/en/docs/guides/plugin/playing-sounds
  - https://hytalemodding.dev/en/docs/guides/prefabs
  - https://hytalemodding.dev/en/docs/guides/plugin/player-death-event

#### Resolved Implementation Decisions

These decisions are locked for the first implementation pass:

- [x] AKOS only validates and uses existing Hytale warps. It does not create or manage warps.
- [x] Minigame warps are named by game order: `first`, `second`, `third`, and so on.
- [x] Game 1 uses existing warp `first`.
- [x] Main lobby return means returning players to the normal Hytale spawn.
- [x] Corpse placements are fixed absolute coordinates.
- [x] Corpses are placed by `VisceralKeyMinigame.onStart(...)`.
- [x] The corpse asset is a prefab from `AkosAssets` with id/path `Corpse`.
- [x] Asset work is external to AKOS code; AKOS only references ids.
- [x] Item ids are simple ids: `Knife`, `Brain`, `Heart`, `Lungs`, `Liver`, and `Flesh`.
- [x] Door id is `Visceral_Door`.
- [x] Door position is the single block at `(139, 55, -2)`.
- [x] Door open state is `OpenDoorOut`.
- [x] Corpse interactions are detected only on the corpse anchor block.
- [x] Corpse footprint is `1` block.
- [x] Corpse rotations can be random.
- [x] Corpse coordinates are in the same world as warp `first`.
- [x] Corpse loot must always be winnable.
- [x] Required organs are guaranteed exactly once per run: one `Brain`, one `Heart`, one `Lungs`, and one `Liver`.
- [x] All non-organ corpses yield `Flesh`.
- [x] Duplicate required organs are not generated.
- [x] Organs are real `ItemStack`s, but objective progress is tracked in `VisceralKeyState`; the inventory is not trusted as source of truth.
- [x] Door interaction removes the held organ item and records that organ as placed in session state.
- [x] The visceral keys door opens automatically after every required organ has been placed.
- [x] The visceral keys door does not complete the minigame.
- [x] Minigame completion is called by trigger volume tooling through a generic AKOS API.
- [x] Door interaction is only on the block at `(139, 55, -2)`.
- [x] Timeout/failure should actually kill registered player entities.
- [x] `/game start visceral_key` should include online players that are in `GameMode.Adventure`; players in `GameMode.Creative` are excluded.
- [x] Disconnected players who reconnect during an active run return to warp `first`.
- [x] AKOS game item cleanup runs before a new game starts, before a run starts, and after a run ends.
- [x] Game item cleanup removes the active minigame's configured item ids; for Game 1 those are `Knife`, `Brain`, `Heart`, `Lungs`, `Liver`, and `Flesh`.
- [x] Debug commands should be generic across all games, not `visceral_key` specific.
- [x] Generic debug additions should include `complete`, `fail`, `timeout`, and `set-state`.

Remaining blockers before implementation:

- None for current Phase 10 gameplay behavior.

Useful runtime notes from source/API inspection:

- AKOS currently has no warp/spawn helper layer.
- Hytale includes `com.hypixel.hytale.builtin.teleport.TeleportPlugin`, `Warp`, and `Teleport`.
- Built-in warp teleporting resolves `TeleportPlugin.get().getWarps().get(name.toLowerCase())`, converts the `Warp` with `warp.toTeleport()`, and adds a `Teleport` component to the player entity store.
- Built-in Hytale spawn teleporting resolves the world spawn from `World.getWorldConfig().getSpawnProvider()` and adds a `Teleport` component to the player entity store.
- Built-in give command creates `new ItemStack(item.getId(), quantity)` and gives it through `Player.giveItem(...)`.
- Prefab placement can resolve an asset prefab through `PrefabStore.findAssetPrefabPath(...)`, load it with `PrefabBufferUtil.getCached(...)`, and paste it with `PrefabUtil.paste(...)`.
- Hytale game modes are `GameMode.Adventure` and `GameMode.Creative`.
- Current `/game start <id>` creates a solo `TeamSession` from the command sender only; Game 1 needs this changed to collect all online adventure-mode players.
- `GameManager.tick()` exists but is not scheduled yet.

#### Registration And Runtime

- [ ] Add `AkosMinigames.registerAll()`.
- [ ] Register `new MinigameDefinition(VisceralKeyMinigame.ID, VisceralKeyMinigame::new)`.
- [ ] Call `AkosMinigames.registerAll()` in `AkosPlugin.setup()` after `MinigameRegistry.init()`.
- [ ] Keep registration before `GameManager.init()` so crash restore works.
- [ ] Confirm `/akos debug list-games` shows `visceral_key`.
- [ ] Add `GameTickService`.
- [ ] Start the tick service from plugin startup after `GameManager.init()`.
- [ ] Stop the tick service before `GameManager.shutdown()`.
- [ ] Tick at `20 TPS` or a fixed `50 ms` interval.
- [ ] Call `GameManager.tick()` only while `GameManager.isRunning()` is true.
- [ ] Catch and log runtime exceptions inside the tick service.

#### Generic Trigger API

- [ ] Add a game-agnostic trigger/progression API callable by trigger volume tooling.
- [ ] Expose a simple completion entry point for triggers, for example `completeActiveMinigame(triggerId)`.
- [ ] Validate that an active session exists before accepting trigger calls.
- [ ] Validate that the calling trigger is allowed for the current minigame when minigame-specific trigger ids are configured.
- [ ] Route trigger completion through the existing `GameManager.complete(MatchResult.COMPLETED)` lifecycle path.
- [ ] Store the last accepted trigger id and active second in session or minigame state for debugging.
- [ ] Make `/akos debug complete` use the same completion API path where practical.
- [ ] Keep this API reusable for later minigames; doors, levers, zones, and scripted tools should call the API instead of owning lifecycle completion directly.

#### Package And Class Shape

- [ ] Add package `com.lynnaris.akos.minigame.visceral`.
- [ ] Add `VisceralKeyMinigame extends AbstractMinigame`.
- [ ] Add `VisceralKeyConfig`.
- [ ] Add `VisceralKeyState`.
- [ ] Add `VisceralKeyStateKeys`.
- [ ] Add `VisceralKeyAssets`.
- [ ] Add `VisceralKeyArena`.
- [ ] Add `VisceralKeyLootTable`.
- [ ] Add `OrganType`.
- [ ] Add `BodyState`.
- [ ] Add `DoorOrganState`.
- [ ] Add `PlayerOrganCarryState`.
- [ ] Add ECS systems under `listener` or a minigame-specific event package.

#### Persisted State

Suggested state key:

- `visceral_key:state`

Suggested DTOs:

```text
VisceralKeyState
  schemaVersion: int
  arenaId: String
  worldId: UUID
  doorOpened: boolean
  failureTriggered: boolean
  completionTriggered: boolean
  completionTriggerId: String?
  completionTriggeredAtActiveSecond: long?
  requiredOrgans: List<OrganType>
  defaultLootItemId: String
  bodies: Map<String, BodyState>
  doorOrgans: Map<OrganType, DoorOrganState>
  warningsSent: Set<Integer>
  players: Map<UUID, PlayerOrganCarryState>

BodyState
  bodyId: String
  blockPosition: Vector3iDTO
  prefabId: String
  opened: boolean
  searchedBy: UUID?
  lootItemId: String?
  organType: OrganType?
  rotationQuarterTurns: int

DoorOrganState
  organType: OrganType
  filled: boolean
  filledBy: UUID?
  filledAtActiveSecond: long?

PlayerOrganCarryState
  acquiredOrgans: Map<OrganType, int>
  placedOrgans: Map<OrganType, int>
  lastInteractionBodyId: String?
  lastPlacedOrgan: OrganType?
```

- [ ] Use the fixed corpse coordinate list as the authoritative body list.
- [ ] Generate body loot and random corpse rotations from `session.getSessionId()` so restore does not reroll opened or unopened bodies.
- [ ] Shuffle the fixed corpse list deterministically per session.
- [ ] Assign exactly one corpse to each required organ: `Brain`, `Heart`, `Lungs`, and `Liver`.
- [ ] Assign `Flesh` to every corpse that does not contain a required organ.
- [ ] Persist the assigned loot item id for every corpse.
- [ ] Mark a body opened before giving loot so a crash cannot duplicate rewards.
- [ ] Give the opened corpse's assigned loot item as a real `ItemStack`.
- [ ] Record obtained required organs in `VisceralKeyState` when they are granted.
- [ ] Do not use player inventory contents as the objective source of truth.
- [ ] Mark a door organ placed only after the correct organ item is removed.
- [ ] Ignore `Flesh` for door progress.
- [ ] Treat missing or invalid `visceral_key` state on restore as a validation failure.

#### Arena Bootstrap

- [ ] Use a fixed handcrafted spaceship room for v1.
- [ ] Use the warp named `first` as the spawn entry point for this minigame.
- [ ] Treat warp-based named spawns as the standard for every minigame, using the game number order: `first`, `second`, `third`, and so on.
- [ ] Resolve the `first` warp to actual player spawn placement at game start.
- [ ] Define the `51` fixed corpse prefab positions below.
- [ ] Add `VisceralKeyArenaConfig` with world id, arena id, spawn warp name, corpse prefab id, corpse positions, door id `Visceral_Door`, door position `(139, 55, -2)`, door open state `OpenDoorOut`, completion trigger ids, and reset targets.
- [ ] On `onSessionCreate`, validate that every corpse position is usable.
- [ ] On `onSessionCreate`, validate that warp `first` exists and is usable.
- [ ] On `onSessionCreate`, validate that prefab `Corpse` exists in asset prefabs.
- [ ] On `onSessionCreate`, validate that items `Knife`, `Brain`, `Heart`, `Lungs`, `Liver`, and `Flesh` exist.
- [ ] On `onSessionCreate`, validate that block id `Visceral_Door` exists at `(139, 55, -2)`.
- [ ] On `onSessionCreate`, validate that `OpenDoorOut` exists on `Visceral_Door`.
- [ ] Before starting the run, remove configured Game 1 items from every registered player: `Knife`, `Brain`, `Heart`, `Lungs`, `Liver`, and `Flesh`.
- [ ] On `onStart`, move registered players to the location resolved from warp `first`.
- [ ] On `onStart`, give every registered player one `Knife`.
- [ ] On `onStart`, paste prefab `Corpse` at every fixed corpse position with the persisted random rotation for that body.
- [ ] Register changed blocks as restore targets before mutating them.
- [ ] On `onRestore`, reapply opened corpses, placed organs, and door state from `VisceralKeyState`.
- [ ] On `onStop`, reset changed blocks/entities to their original state.
- [ ] After success, failure, stop, or abort, remove configured Game 1 items from every registered player: `Knife`, `Brain`, `Heart`, `Lungs`, `Liver`, and `Flesh`.
- [ ] On failure, stop, or abort, return players to the main lobby by sending them to the normal Hytale spawn.
- [ ] On success, rely on the trigger volume completion API; door opening alone does not complete the session.

Fixed corpse prefab positions:

```text
(136, 55, -51)
(136, 55, -46)
(135, 55, -43)
(128, 55, -44)
(112, 53, -45)
(109, 53, -50)
(102, 53, -53)
(104, 53, -45)
(104, 53, -38)
(115, 55, -36)
(112, 55, -36)
(110, 55, -24)
(128, 55, -25)
(119, 55, -28)
(125, 55, -35)
(140, 55, -24)
(141, 55, -30)
(139, 55, -36)
(133, 55, -32)
(122, 58, -53)
(118, 58, -57)
(123, 58, -60)
(128, 58, -55)
(127, 55, 29)
(135, 55, 32)
(138, 58, 17)
(151, 57, 17)
(150, 55, 24)
(149, 55, 30)
(143, 55, 55)
(153, 55, 50)
(153, 55, 40)
(142, 56, 47)
(139, 55, 42)
(133, 55, 48)
(122, 55, 46)
(113, 55, 43)
(111, 55, 33)
(110, 55, 25)
(119, 55, 25)
(111, 55, 15)
(108, 55, 33)
(103, 55, 37)
(105, 55, 30)
(103, 55, 20)
(98, 55, 23)
(119, 55, 21)
(133, 55, 22)
(124, 55, 41)
(133, 55, 39)
(121, 55, 33)
```

#### Corpse Search Loop

- [ ] Add `VisceralKeyUseBlockSystem extends EntityEventSystem<EntityStore, UseBlockEvent.Pre>`.
- [ ] Register it with `plugin.getEntityStoreRegistry().registerSystem(...)`.
- [ ] Return unless the active session minigame id is `visceral_key`.
- [ ] Read `event.getTargetBlock()` and `event.getBlockType().getId()`.
- [ ] Resolve the target block position to a `BodyState` by exact anchor block coordinate.
- [ ] Ignore corpse prefab footprint expansion; each corpse is treated as one interactable block.
- [ ] Require the held item id to be `Knife`.
- [ ] Cancel the event when AKOS consumes the interaction.
- [ ] If the body is already opened, send feedback and do nothing.
- [ ] Mark the body opened in `VisceralKeyState`.
- [ ] Play cut/search sound at the body position.
- [ ] Spawn blood or flesh particles at the body position.
- [ ] Add the assigned loot `ItemStack` to the player's inventory.
- [ ] If the assigned loot is one of the four required organs, record it in `VisceralKeyState` immediately after a successful inventory transaction.
- [ ] If the assigned loot is `Flesh`, record the opened body but do not change required-organ progress.
- [ ] If inventory add fails, drop the assigned loot item at the corpse position and track it if the item entity API is usable.
- [ ] Save the session after every opened body.

#### Visceral Keys Door Loop

- [ ] Reuse `VisceralKeyUseBlockSystem` for door interaction, or split door handling into a dedicated system.
- [ ] Resolve the target block position to exactly `(139, 55, -2)`.
- [ ] Require the target block id to be `Visceral_Door`.
- [ ] Require the held item id to be one of `Brain`, `Heart`, `Lungs`, or `Liver`.
- [ ] Reject `Flesh` and every non-organ item with feedback.
- [ ] If that organ has already been placed, cancel the event, play reject feedback, and keep the item.
- [ ] If that organ has not been placed, remove one item from the held item container or active inventory slot.
- [ ] Mark the organ placed in `VisceralKeyState`.
- [ ] Record the placing player and active second.
- [ ] Spawn accept particles and play insertion sound.
- [ ] Save the session after every placed organ.
- [ ] After each insertion, check whether all four organ types are placed.

#### Door Opening And Trigger Completion

- [ ] When every organ is placed, set `doorOpened=true`.
- [ ] Open the visceral keys door automatically by setting `Visceral_Door` to `OpenDoorOut`.
- [ ] Play door-open sound and particles.
- [ ] Show door-open/proceed feedback.
- [ ] Save the session after opening the door.
- [ ] Do not call `GameManager.complete(...)` from the door interaction.
- [ ] Keep the session running after the door opens.
- [ ] Complete the room only when trigger volume tooling calls the generic AKOS completion API.
- [ ] When trigger completion is accepted, set `completionTriggered=true`, persist the trigger id, and route to `GameManager.complete(MatchResult.COMPLETED)`.
- [ ] Confirm match history records completion.
- [ ] Confirm rankings record the time under the correct team-size bucket.

#### Timer, Failure, And Death

- [ ] Add `VisceralKeyConfig.timeLimit = Duration.ofMinutes(3)`.
- [ ] In `onTick(session)`, read `session.getAccumulatedActiveTime()`.
- [ ] Send warnings at `60`, `30`, `10`, `5`, `4`, `3`, `2`, and `1` seconds remaining.
- [ ] Store sent warning seconds in `VisceralKeyState.warningsSent`.
- [ ] At timeout, set `failureTriggered=true`.
- [ ] Play monster impact sound and failure title.
- [ ] Optionally replace or damage room blocks visually, only if reset targets are already registered.
- [ ] Kill every alive registered player entity.
- [ ] Mark every alive registered player dead in session state.
- [ ] Complete the session with `MatchResult.FAILED`.
- [ ] Add `AkosPlayerDeathSystem extends DeathSystems.OnDeathSystem`.
- [ ] When a registered player dies, call `GameManager.markPlayerDead(playerUuid)`.
- [ ] If every registered player is dead, call `GameManager.complete(MatchResult.FAILED)`.
- [ ] Ensure timeout and all-dead failure can only complete the session once.

#### Interaction Guards

- [ ] Add a `BreakBlockEvent` and `DamageBlockEvent` guard for AKOS arena blocks.
- [ ] Cancel breaking/damaging corpses and door blocks during active play unless AKOS is handling the intended interaction.
- [ ] Add a `PlaceBlockEvent` guard if normal player block placement is possible inside the arena.
- [ ] Add a `DropItemEvent.PlayerRequest` guard for required organs if dropped organs would make the objective unrecoverable.
- [ ] Add `InteractivelyPickupItemEvent` handling only if organ drops are supported.

#### HUD, Audio, And VFX

- [ ] Use `EventTitleUtil.showEventTitleToPlayer(...)` for objective start, warnings, success, and failure.
- [ ] Use player messages for debug-readable progress updates.
- [ ] Use `SoundEvent.getAssetMap().getIndex(...)` to resolve sound ids.
- [ ] Use `SoundUtil.playSoundEvent3d(...)` for corpse, door, and monster sounds.
- [ ] Use `ParticleUtil.spawnParticleEffect(...)` for blood bursts, door reject/accept, and door opening.
- [ ] Later, add `VisceralKeyHud extends CustomUIHud` with remaining time, organ slots, and bodies searched.

#### Asset Ids Consumed By Code

Asset creation is outside this implementation. The plugin should validate and consume these ids only:

- [ ] `Knife`: item/tool used to open corpses.
- [ ] `Brain`: required organ item.
- [ ] `Heart`: required organ item.
- [ ] `Lungs`: required organ item.
- [ ] `Liver`: required organ item.
- [ ] `Flesh`: default corpse loot item for non-organ corpses.
- [ ] `Corpse`: prefab placed at each fixed corpse coordinate.
- [ ] `Visceral_Door`: single door block at `(139, 55, -2)`.

#### Debug And Validation

- [ ] Keep debug commands generic across all games.
- [ ] Use existing generic debug commands where possible: list games, inspect session, save now, restore, reset session, reset world, history, and rankings.
- [ ] Add `/akos debug complete`.
- [ ] Add `/akos debug fail`.
- [ ] Add `/akos debug timeout`.
- [ ] Add `/akos debug set-state`.
- [ ] Keep every debug command minigame-agnostic by routing through `GameManager` and active session state.
- [ ] Test solo completion.
- [ ] Test `2`, `3`, and `4` player completion.
- [ ] Test more than `4` players cannot start.
- [ ] Test non-registered players cannot join an active match.
- [ ] Test disconnect creates recovery state.
- [ ] Test reconnect restores participation.
- [ ] Test timeout fails all connected and disconnected registered players.
- [ ] Test all-player death fails exactly once.
- [ ] Test save/restore with unopened bodies.
- [ ] Test save/restore with opened bodies.
- [ ] Test save/restore with partially placed door organs.
- [ ] Test save/restore after door opened but before session cleanup.
- [ ] Confirm changed bodies and door blocks reset after stop.
- [ ] Confirm `./gradlew build` passes.

### Phase 11: Game 2 - `Mechanical Blackout`

- [ ] Implement the second minigame on top of the framework.
- [ ] Validate multi-room progression and partial team survival outcomes.
- [ ] Test late-session edge cases, especially reconnect and door timer behavior.

### Phase 12: Game 3 - `Trap Visor`

- [ ] Implement trap and generator flow using the shared framework.
- [ ] Test timer expiration, team wipes, and successful completion.

### Phase 13: Game 4 - `Protect the Door`

- [ ] Implement door health, reinforcement flow, and scanner punishments.
- [ ] Test objective failure, survival timeout, and team elimination cases.

### Phase 14: Game 5 - `Stealth`

- [ ] Implement noise tracking, strike rules, and monster reaction flow.
- [ ] Test solo and multiplayer outcomes across different team sizes.

### Phase 15: Game 6 - `Escape`

- [ ] Implement pod repair flow, shared room pressure, and escape completion logic.
- [ ] Test partial escape outcomes, timeout, and restored session correctness.

### Phase 16: Full Project Validation

- [ ] Test all minigames with `1`, `2`, `3`, and `4` player teams.
- [ ] Test disconnect/reconnect behavior across all minigames.
- [ ] Test restart/crash recovery with an active saved session.
- [ ] Test rankings and history classification per team-size category.
- [ ] Review debug commands and recovery workflow end to end.

## Non-Goals For The First Pass

- Building designer-facing editors.
- Solving every map-authoring workflow.
- Over-optimizing MySQL before JSON flow is proven.
- Creating a full cinematic/transition system before core session flow works.

## Definition of Done For The Framework

The framework is ready for broader minigame development when:

- one game can be started and stopped safely
- invalid lifecycle calls fail cleanly
- the framework blocks more than four players
- only registered players can participate
- disconnected players can be restored through saved state
- active gameplay time is tracked correctly
- session data survives restart
- persistence provider is configurable
- debug commands exist to inspect and recover state
