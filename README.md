# Alien Hexapod Stalker — Forge 1.20.1

**Version:** 1.2.3

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: `/summon alien:tripod`
- The entity inherits from Minecraft's `IronGolem` class and uses the same `MobCategory.MISC` category as the vanilla iron golem, so it is not registered as a hostile monster.
- To make every Visceral part bloodless, open `K → Mobs and weapons`, select `alien:tripod`, and set the head, body, and all six legs to the `Metal` material. On old Visceral profiles, also turn `Limb loss` and `Dismemberment` off; those two values may persist from an older config.
- It follows nearby players at a measured distance and does not attack them.

## Model skeleton and movement
- Uses the exact user-supplied `model-source/exxe.bbmodel` with 112 cube elements and 13 groups.
- The redundant `bone5` wrapper is flattened into the main torso because the two pivots and rotations are identical. All six leg bones are now direct children of the torso bone, preserving world-space geometry while improving ragdoll attachment.
- Six-leg movement alternates diagonal tripod support sets. Each leg has its own stance, lift, reach, outward sweep and a small touchdown probe. This is a bone-driven approximation rather than terrain-raycast inverse kinematics.
- Collision box remains narrow so the player can approach between the legs.

## Mechanical sound design
- The build generates original long-range horn, heavy metallic steps, servo movement, metallic impact and shutdown sounds as Vorbis OGG resources. These are original mod sounds, not audio extracted from the film.
- GitHub Actions installs ffmpeg and the Python audio-generation dependencies before packaging the mod.
\n## Visceral compatibility
- The entity now extends `IronGolem` so Visceral can recognise it through the golem class rather than treating it as an ordinary flesh-based monster.
- The `visceral:no_ragdoll` tag is not used; the corpse remains enabled.
- Visceral 1.1.2 keeps existing limb-loss config values. If an old profile still has limb loss enabled, turn **Limb loss** and **Dismemberment** off in its K menu. The torso now directly parents all six legs, so their ragdoll skeleton does not depend on the removed wrapper bone.

## Build
GitHub Actions runs `gradle --no-daemon build` on Java 17 and uploads `Alien-Hexapod-1.2.3`.
