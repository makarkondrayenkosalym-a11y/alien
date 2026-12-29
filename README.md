# Alien Tripod — Forge 1.20.1

A horror-style alien war machine redesigned as a colossal three-legged hunter.

## Target
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17

## Build
Run `gradle --no-daemon build`. The jar is written to `build/libs/Alien-Tripod-1.0.0.jar`.

## In game
- Spawn egg: Creative inventory → Spawn Eggs → Tripod Spawn Egg.
- Command: `/summon alien:tripod`.
- Very rare natural Overworld spawns are enabled.
- Approximate height: 10 blocks; collision width: 6.4 blocks.
- It tracks nearby players, attacks at close range, and moves with a staggered three-leg gait.

## Model
The Blockbench source model and a standalone texture atlas are supplied as separate model assets. The Java renderer is in `src/main/java/com/makar/alien/client/TripodModel.java`.
