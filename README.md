# Alien Hexapod Stalker — Forge 1.20.1

**Version:** 1.2.2

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: `/summon alien:tripod`
- Creative spawn egg: Spawn Eggs tab
- Entity collision box: 2.0 × 17.0 blocks (narrow central hitbox)

## Uploaded Blockbench model
- Runtime geometry is loaded from the exact user-supplied `model-source/exxe.bbmodel`; it is not reconstructed from placeholder cubes.
- The model contains 112 cube elements and 13 groups, including the six authored leg groups and two additional side-appendage groups.
- The importer preserves group hierarchy, pivots, cube rotations, and source geometry, converting Blockbench Y-up coordinates to Minecraft Y-down coordinates.
- The lower foot plane is calculated at 132.67 model units. The root offset now also compensates for Minecraft's standard `LivingEntityRenderer` translation of 1.501 blocks, which caused the previous model to float.

## Materials and movement
- A 2048×2048 opaque metal atlas is generated at build time.
- The head uses a brighter polished titanium finish with broad soft reflections and fine directional brushing; harsh repeated plate grids and noisy random patches have been removed.
- Legs, side panels, and the central chassis use coordinated graphite, satin steel, and dark gunmetal finishes.
- The six legs now use an alternating diagonal tripod gait. Each authored leg has its own recovery lift and fore/aft swing, with a restrained chassis counter-bob.
- Ravager/Warden sounds remain disabled.

## Visceral compatibility
- The previous `visceral:no_ragdoll` tag has been removed. That tag explicitly suppresses both ragdolls and gore, so it prevented the tripod from leaving a physical body. Visceral can now process its death normally.

## Build
GitHub Actions runs `gradle --no-daemon build` on Java 17 and uploads `Alien-Hexapod-1.2.2`. The generated texture is included in the JAR at `assets/alien/textures/entity/tripod.png`.
