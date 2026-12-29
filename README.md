# Alien Hexapod Stalker — Forge 1.20.1

**Version:** 1.2.1

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: `/summon alien:tripod`
- Creative spawn egg: Spawn Eggs tab
- Entity hitbox: 8.6 × 17.4 blocks

## Uploaded Blockbench model
- Runtime geometry is loaded from the exact user-supplied `model-source/exxe.bbmodel`; it is not reconstructed from placeholder cubes.
- The model contains 112 cube elements and 13 groups, including all six authored leg groups and two additional side-appendage groups.
- The model's own extended leg geometry is preserved. No second leg-stretch operation is applied.
- The importer preserves group hierarchy, pivots, cube rotations, and source geometry, converting Blockbench Y-up coordinates to Minecraft Y-down coordinates.
- At the runtime 4.2× scale, the calculated model envelope is approximately 16.8 blocks high and 8.2 blocks across its widest horizontal axis. The root offset is calculated from the transformed cube corners so the lowest foot plane sits at the entity's ground level.

## Materials and animation
- The source file has no embedded texture or animation data.
- The mod generates a 2048×2048 opaque metal atlas at build time. Separate atlas quadrants are used for dark leg armor, the brighter polished sensor crown, matching side appendages, and the central gunmetal hull.
- Mirrored legs use the same material region to keep the finish consistent and symmetric.
- The existing six-leg gait and subtle sensor/chassis movement are runtime animations; the original mesh and bone pivots remain intact.
- Unrelated Ravager/Warden sounds remain disabled.

## Compatibility
- The entity is marked with the `visceral:no_ragdoll` entity-type tag to suppress ragdoll handling in compatible Visceral versions.

## Build
GitHub Actions runs `gradle --no-daemon build` on Java 17 and uploads `Alien-Hexapod-1.2.1`. The generated texture is included in the JAR at `assets/alien/textures/entity/tripod.png`.
