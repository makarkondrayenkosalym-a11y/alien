# Alien Hexapod Stalker — Forge 1.20.1

**Version:** 1.2.4

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: `/summon alien:tripod`
- The entity inherits from Minecraft's `IronGolem` class and uses `MobCategory.MISC`.
- Visual model scale doubled from 4.2× to 8.4×. The narrow collision core remains 2.2 blocks wide to let players approach the legs; its height is 34 blocks to cover the enlarged model.

## Movement and player search
- When no player is nearby, it chooses long patrol destinations 48 blocks away through loaded terrain.
- It detects and follows the nearest non-spectating player within 144 horizontal blocks, approaching from behind and stopping roughly 12 blocks away.
- The six authored leg groups move through three sequential, paired tripod phases: planted load, recovery lift, long reach and probing touchdown. The high chassis rolls and sways rather than bobbing like an ordinary quadruped.
- When idle, the legs continue small staggered feeler/probe movements and the head scans slowly.
- Player searching and patrol happen only while the entity's chunk is loaded; Minecraft does not tick entities across unloaded chunks or teleport them across the world.

## Model skeleton
- Uses the exact user-supplied `model-source/exxe.bbmodel` with 112 cube elements and 13 groups.
- The redundant `bone5` wrapper is flattened into the torso because both pivots and rotations are identical. All six leg bones are direct children of the torso bone for better ragdoll attachment.
- The model uses doubled coordinates and a recalculated ground offset to keep the feet on the terrain.

## Mechanical sounds
- Build-generated original long-range horn, heavy metallic steps, servo movement, metallic impact and shutdown sounds. These are original mod sounds and are not ripped from the film.

## Visceral compatibility
- The entity inherits from `IronGolem` so material systems can identify it as a golem, but the entity remains corpse/ragdoll enabled.
- To suppress blood, set the head, body and all six legs to `Metal` in Visceral's `K → Mobs and weapons` screen. On old profiles, also turn off `Limb loss` and `Dismemberment` if previously enabled.

## Build
GitHub Actions runs `gradle --no-daemon build` on Java 17 and uploads `Alien-Hexapod-1.2.4`.
