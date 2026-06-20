# AKOS

## Table of Contents

1. Game Specs
2. Game Overview
3. Core Loop and Mechanics
4. Systems
5. Narrative
6. Art Direction

## Game Specs

Genre: Horror  
Platform: Hytale  
Visual Style: To be defined  
Target Audience: Ages 12 and up  
Estimated Duration: 10 to 15 minutes

## Game Overview

### Overview

Game jam project built around the theme "Minigames + Horror".

### Project Goal

Create several short horror-themed minigames connected through a single gameplay experience.

### Concept

The game takes place inside a spaceship. Players must survive a series of horror minigames while a Lovecraftian cosmic creature stalks them and tears the ship apart.

### Game Pillars

1. A distinctive visual identity.
2. Clear and responsive audio feedback.
3. A unique, tense, and terrifying atmosphere.
4. A constant feeling of vulnerability and danger.

### Experience Goal

Deliver an experience that is fun, intense, and unsettling, capable of creating tension, horror, disgust, and shock.

### Design Goals

- Create striking minigames that fit the horror theme.
- Make them entertaining and easy for players to understand.
- Design them to be replayable.
- Ensure they work in both single-player and multiplayer.

## Core Loop and Mechanics

### Minigame 1: "Visceral Key"

Players begin in a central room. From the start, the presence of the cosmic monster is strongly felt. A massive door, fused with the creature's flesh, blocks the way forward.

**Objective:**  
Find the required organs and place them into the door to open it.

**Context:**  
The door contains cavities shaped like human organs. Bodies are scattered across the room, and players must search them to find the correct pieces.

**Mechanics:**

- **Opening bodies:** Players can use a knife to cut open human corpses. Doing so gives them a chance to obtain an organ.
- **Door activation:** Once all the correct organs are placed, the door opens and the team can move to the next room.

**Time Condition:**  
Players have 3 minutes to complete the objective. If time runs out, the monster notices them, destroys that section of the ship, and everyone dies.

### Minigame 2: "Mechanical Blackout"

After entering the next room, the door closes behind the players. A loud impact signals that the monster has struck the ship. As a result, the power system fails and the area goes dark. At the same time, hundreds of robots begin behaving erratically due to a server failure.

**Objective:**  
Move through the rooms, avoid the robots, and find the access card needed to advance.

**Mechanics:**

- **Flashlight:** The flashlight has limited durability. Shining it directly into a robot's eyes overloads its visual sensors, stunning it for a few seconds.
- **Lockers:** Lockers are scattered throughout the area. One of them contains the access card for the next zone.
- **Access Card:** Allows players to open the door to the next minigame.

The minigame ends when:

- All players die.
- One or more players make it through, but the remaining players die.
- All players successfully advance.

**Additional Rule:**  
Once at least one player enters the next room, a 1 minute and 30 second timer begins. When the timer ends, the door closes and gas kills any players still trapped in the previous room.

### Minigame 3: "Trap Visor"

Players reach a set of hallways filled with traps.

**Objective:**  
Activate 4 levers connected to generators to restore power, disable the traps, and open the exit door.

**Mechanics:**

- **Visor:** Lets players detect traps for a short period of time. It can reveal fake blocks, spikes, pits, lasers, and other dangers.
- **Generators:** Each generator is reactivated by pulling its lever.

**Time Condition:**  
Players have between 3 minutes and 30 seconds and 4 minutes to complete the challenge.

The minigame ends when:

- All players die.
- All 4 levers have been activated.
- Time runs out.

### Minigame 4: "Protect the Door"

Players are trapped in a room while a grotesque giant monster tries to break down the main door. The room's security system is still active.

**Objective:**  
Reinforce and repair the door so the monster cannot break in before the event ends.

**Mechanics:**

- **Barricading:** Players can use boxes and other materials to repair the door by interacting with it.
- **Door:** The door has a health bar. If it reaches 0, the monster breaks in and kills the players.
- **Scanner:** Every 15 to 20 seconds, a movement scanner sweeps the room. If it detects a player moving during the scan, security turrets activate and kill that player.

The minigame ends when:

- All players die.
- The door breaks and the monster gets in.
- Time runs out.

### Minigame 5: "Stealth"

Players enter a relatively small but long room. A horrifying creature lives there. It cannot see, but it can hear and smell with great precision.

**Objective:**  
Cross the room and reach the other side while making as little noise as possible.

**Time Condition:**  
Players have 2 minutes and 30 seconds to reach the next room.

**Mechanics:**

- **Monster:** The AI reacts to loud sounds and can also sense a player standing directly in front of it.
- **Hazards:** The map contains many noise-making elements such as puddles, broken glass, loose objects, movable chairs, and bottles.
- **Sound Meter:** Each player has a sound meter that ranges from green to red.
- **Low or no noise:** The meter stays green.
- **Moderate noise:** The meter rises to yellow and gives the player 1 strike.
- **Loud noise:** Gives the player 2 strikes.
- **Monster reaction:** If it hears a medium or loud noise, it moves toward the source of the sound.
- **Strikes:** At 4 strikes, the monster immediately detects and kills the player.

The minigame ends when:

- All players die.
- All players reach the next room.
- Time runs out.

### Minigame 6: "Escape"

Players arrive at the emergency pod bay. There are 4 escape pods available, and alarms begin blaring as the monster tears the ship apart.

**Objective:**  
Repair the assigned escape pod in order to survive.

Each pod requires:

1. Battery
2. Fuel
3. Manual malfunction repairs

**Time Condition:**  
Players have 2 minutes and 30 seconds to complete the process.

**Mechanics:**

- **Repair Panel:** Players must complete 3 microgames:
  1. Turn 3 valves until they align with an orange marker on a meter.
  2. Enter a 4-digit code shown on the screen.
  3. To be defined.
- **Fuel Station:** There are 2 charge bars that rise when their respective buttons are pressed. The goal is to make both bars reach the target point at the same time.
- **Repeat Process:** This must be completed twice to obtain one fuel tank.
- **Battery:** Located in the center of the room. Players only need to pick it up and install it; there is no puzzle involved.

**Resolution:**  
Once the pod is repaired and both the fuel and battery are installed, the player can escape.

The minigame ends when:

- The players die.
- All players escape.
- Time runs out.

## Narrative

### Premise

You wake up aboard a spaceship alongside other crew members. A cosmic monster has invaded the ship, and you must escape before it destroys everything.

### Player Fantasy

You are a pseudo-robot crew member with no memory of your past, but with one clear objective: escape.
