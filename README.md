# Battlecode 2022: PythonIsUnbreakable

An autonomous agent developed for the MIT Battlecode 2022 competition, featuring custom rubble-aware pathfinding, symmetry detection, and strategic multi-unit coordination.

---

## Project Overview

This repository contains my entry for **MIT Battlecode 2022**, a premier collegiate programming competition. While the project uses the official scaffold, the core logic and strategy reside within the `PythonIsUnbreakable` player.

### 🚀 Direct Link to My Code
All custom logic, pathfinding algorithms, and unit strategies are located here:
👉 **[`src/PythonIsUnbreakable/`](src/PythonIsUnbreakable/)**

## Key Technical Highlights

*   **Rubble-Aware Navigation:** Implemented a custom pathfinding heuristic in `Navigation.java` (`navigate4`) that calculates movement efficiency by balancing distance-to-target against terrain traversal costs (rubble cooldowns).
*   **Map Symmetry Detection:** Developed a system (`wich_symmetrie`) to identify map symmetries (horizontal, vertical, or rotational) early in the game. This allows the bot to predict enemy starting locations using only local sensor data and shared memory.
*   **Specialized Unit Micro:** Designed unique behaviors for different unit types including:
    *   **Archon:** Strategic unit production and territory control.
    *   **Miner:** Optimized resource gathering.
    *   **Soldier & Sage:** Combat micro and target prioritization.
*   **Inter-unit Communication:** Utilized Battlecode's shared array system to coordinate strategy across the entire robot team in real-time.

## About Battlecode

Battlecode is an annual programming competition organized by MIT. Teams program autonomous "robots" that compete in a real-time strategy game. The challenge requires balancing resource management, pathfinding, and combat strategy under strict computation limits (bytecodes per turn).

## How to Run

The project uses the Gradle build system. To run a match featuring the `PythonIsUnbreakable` bot:

1.  **Run a headless match:**
    ```bash
    ./gradlew run -PteamA=PythonIsUnbreakable -PteamB=examplefuncsplayer
    ```
2.  **View with the client:**
    *   Unpack the client: `./gradlew unpackClient`
    *   Open the visualizer in the `client/` directory and load the replay from `matches/`.

---

### Technical Stack
*   **Language:** Java 8 (Strictfp for determinism)
*   **Build Tool:** Gradle
*   **Key Algorithms:** Heuristic Pathfinding, Symmetry Detection, State Machines.
