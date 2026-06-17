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

- [ ] Implement the first playable version on top of the framework.
- [ ] Hook up its objective flow, time limit, and failure states.
- [ ] Test start, stop, restore, disconnect, reconnect, and timeout cases.
- [ ] Refine shared APIs based on real usage.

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
