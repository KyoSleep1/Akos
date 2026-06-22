# AKOS

## Table of Contents

1. Game Specs
2. Game Overview
3. Core Loop and Mechanics
4. Systems
5. Narrative
6. Art Direction
7. Scope Notes

## Game Specs

Genre: Horror / Escape  
Platform: Hytale  
Game ID: `infested`  
Visual Style: To be defined  
Target Audience: Ages 12 and up  
Estimated Duration: 10 to 15 minutes  
Players: 1 to 4

## Game Overview

### Overview

Game jam project built around the theme "Minigames + Horror".

The original multi-minigame structure has been reduced into a single focused horror escape game. Players are trapped inside an infested spaceship and must push through the ship, search bodies and lockers, avoid living bodies, open the Visceral Door, and escape.

### Project Goal

Create one compact, complete, multiplayer-compatible horror experience that can realistically be finished for the jam.

### Concept

Players begin inside a room aboard an infested spaceship. To start the run, they must open the room's door and move into the ship.

Their main objective is to escape. To do that, they must force their way through the ship until they reach the Visceral Door, a grotesque flesh door blocking the final escape route.

Along the way, players cut open bodies with a knife to search for usable organs, fake organs, or nothing. They also search lockers for an access card that allows them to open locked ship doors. Living bodies roam the ship like chasers, pursuing players and making progress harder. Their pressure increases as the team advances.

### Game Pillars

1. A tense and disgusting spaceship horror atmosphere.
2. Clear objectives that players can understand quickly.
3. Simple interactions with strong feedback.
4. Constant vulnerability from living bodies and uncertain loot.
5. A scope small enough to finish and polish for the jam.

### Experience Goal

Deliver a short, intense escape experience that creates tension, disgust, panic, and relief without requiring several separate minigames.

### Design Goals

- Keep the game understandable from the first room.
- Make every mechanic serve the escape objective.
- Preserve multiplayer support for 1 to 4 players.
- Reuse the existing restart, session, utility, persistence, and recovery systems.
- Reuse and adapt the existing Visceral Key work instead of building unrelated minigames.
- Prioritize a playable end-to-end loop over extra mechanics.

## Core Loop and Mechanics

### Main Objective

Escape the infested spaceship.

### Sub-Objectives

1. Open the starting room door.
2. Move through the ship.
3. Find an access card in the lockers.
4. Open locked ship doors with the access card.
5. Search bodies for the organs needed by the Visceral Door.
6. Survive or avoid the living bodies.
7. Open the Visceral Door.
8. Reach the escape trigger.

### Player Flow

1. Players spawn in the starting room.
2. Players open the first door to begin the run.
3. Players explore the ship route.
4. Players use a knife to open bodies.
5. Bodies can reward real organs, fake organs, or nothing.
6. Players search lockers to find an access card.
7. Players use the access card to open locked doors.
8. Living bodies chase players and increase in number or intensity as progress increases.
9. Players reach the Visceral Door.
10. Players insert the required real organs into the Visceral Door.
11. The Visceral Door opens.
12. Players escape through the final route or trigger.

### Win Condition

The team wins when the Visceral Door has been opened and at least one registered player reaches the escape point.

### Failure Conditions

The team fails when all registered players die.

An optional global timer may be kept if the team needs more pressure, but the preferred jam scope is to let living bodies and route pressure carry the tension.

## Systems

### Starting Room Door

Players begin in a small room. Opening the room's door starts the actual escape route.

Purpose:

- Gives players a clear start moment.
- Lets the team orient before danger begins.
- Creates a clean transition from setup into active gameplay.

### Opening Bodies

Players can open bodies using a knife.

Interaction:

- The player must hold right click with a knife in hand.
- The body requires a configured amount of time to open fully.
- Once opened, the body cannot be opened again.

Possible results:

- real organ
- fake organ
- nothing

Design notes:

- Real organs are used for the Visceral Door.
- Fake organs are decoys and should not count toward the final door.
- Empty bodies create uncertainty and force players to keep searching.
- The game state should decide what each body contains; player inventory should not be trusted as objective truth.

Jam fallback:

- If true hold interaction is too risky, repeated right-click interactions can advance an open-progress value.

### Organs

Real organs are the key items needed to open the Visceral Door.

Recommended first-pass organs:

- Brain
- Heart
- Lungs
- Stomach

The exact organ list can be adjusted to match available assets.

### Fake Organs

Fake organs look useful but do not satisfy the Visceral Door.

Purpose:

- Adds uncertainty.
- Makes body searching less deterministic.
- Creates small moments of doubt without adding a separate puzzle.

### Lockers

Lockers are searchable objects placed around the ship.

Behavior:

- A locker can be searched once.
- One locker contains the access card.
- Other lockers may contain nothing or minor flavor loot if time allows.

MVP scope:

- Use one access card.
- The access card is a shared team objective once found.

### Access Card

The access card allows players to open locked ship doors.

Behavior:

- The card is found in a locker.
- Once found, the team can open configured access-card doors.
- The card can exist as a real item, but shared game state is the authoritative source.

### Access-Card Doors

Locked doors block progress through the ship.

Behavior:

- Doors cannot be opened until the access card has been found.
- After the access card is found, interacting with a locked door opens it.
- Opened doors stay open for the session.

### Living Bodies

Living bodies are the main enemy pressure.

Behavior:

- They behave similarly to zombies or chasers.
- They pursue players through the ship.
- They try to obstruct progress and punish slow searching.
- Their pressure increases as players progress.

Progress scaling examples:

- after the starting door opens: low pressure
- after the access card is found: increased pressure
- after locked doors open: more pressure
- near the Visceral Door: highest pressure

MVP scope:

- Use the simplest available hostile or chaser behavior.
- The goal is to make players feel hunted, not to build complex AI.

### Visceral Door

Behavior:

- It accepts real organs.
- It rejects fake organs and unrelated items.
- Once the required real organs are inserted, it opens.
- Opening it does not instantly complete the game.
- Players must still reach the final escape point.

This system should reuse as much of the existing Visceral Key door behavior as possible.

### Escape Point

After opening the Visceral Door, players must reach the escape point.

Behavior:

- A trigger volume or similar map tool completes the session.
- Completion should use the existing game completion flow.
- Match history and rankings should still work.

### Multiplayer

The game should support 1 to 4 players.

Rules:

- Only registered players are part of the active session.
- Non-registered players should not join a session already in progress.
- Disconnect/reconnect handling should continue to use the existing framework.
- A team can win if at least one registered player escapes.

## Narrative

### Premise

You wake up aboard a spaceship infested by something organic and hostile. The ship is no longer safe, and the only way out is blocked by the Visceral Door.

### Player Fantasy

You are a stranded crew member trying to escape a dying ship while cutting through bodies, forcing open locked routes, and being hunted by living corpses.

### Tone

The tone should be tense, grim, and visceral. The horror should come from limited time to think, disturbing body interactions, and the feeling that the ship itself is becoming hostile.

## Art Direction

To be defined.

Recommended direction:

- infested spaceship corridors
- organic growth fused into mechanical walls
- bloody bodies used as searchable objects
- lockers and locked security doors
- grotesque flesh door as the final landmark
- living bodies with clear hostile silhouettes

## Scope Notes

### Keep

- Existing game framework.
- Restart and restore support.
- Multiplayer session support.
- Utility systems.
- Debug tooling.
- Existing Visceral Key body, organ, and flesh-door work where useful.

### Cut For Jam

The following concepts are no longer separate minigames for the jam:

- Mechanical Blackout
- Trap Visor
- Protect the Door
- Stealth
- Escape pod repair

Ideas from those concepts can still be reused as small map details or simple obstacles, but they should not become separate systems unless the main escape loop is already complete.
