# Alien Hexapod Stalker — Forge 1.20.1

This version renders **the original model supplied by Makar**. The runtime model is not a reconstruction: it loads the original Blockbench file with its 95 cube elements, 11 groups, original pivots, and all six authored leg groups (`bone6`–`bone11`). Geometry and hierarchy are preserved; the runtime applies only coordinate conversion and a uniform 4.2× scale to reach roughly 10 blocks in height.

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0 or newer 47.x build
- Java 17
- Spawn command: `/summon alien:tripod`
- Creative spawn egg: Spawn Eggs tab
- Entity hitbox: 6.6 × 10.6 blocks

## Model and appearance
- Original source: `model-source/exe-original.bbmodel.gz.b64` (the exact supplied `.bbmodel`, gzip-compressed and Base64-wrapped for a text-safe source file; the mod decodes it at runtime).
- The original file contains 95 cubes and 11 groups, including the six original leg groups. It did not contain a texture or animation data.
- `TripodModel` loads that source model at runtime, retaining group parenting, cube pivots, and rotations. The six legs use alternating tripod phases; the sensor crown tracks the target gently and the chassis has a subtle idle settle.
- A 1024×1024, fully opaque gunmetal atlas is generated during every build. It uses separate materials for leg plating, the sensor crown, side appendages and central hull, with restrained copper seams and low-intensity teal sensor traces. The old placeholder texture and the incorrectly reconstructed Blockbench model are removed.

## Build
GitHub Actions runs `gradle --no-daemon build` on Java 17 and uploads `Alien-Hexapod-1.2.0`. The generated texture is included in the JAR at `assets/alien/textures/entity/tripod.png`.
