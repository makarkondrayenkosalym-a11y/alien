# Alien Hexapod Stalker — Forge 1.20.1

**Version:** 1.2.9

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: \`/summon alien:tripod\`
- The entity inherits from Minecraft's \`IronGolem\` class and uses \`MobCategory.MISC\`.
- Visual model scale: 9.0×. The collision core remains 2.2 blocks wide and 36.5 blocks tall.

## Articulated movement
- Every one of the six legs has a three-part hierarchy: upper strut, moving knee section and lower foot section.
- Registered Forge's normal entity-gravity attribute (0.08) in the custom attribute supplier; this prevents the null-gravity ticking crash on Forge 1.20.1.
- The original long metallic beam in each leg is split into three continuous pieces. The split pivots are calculated through the beam's original Blockbench rotation, so the neutral pose preserves the uploaded model's geometry.
- Each leg's root pivot is recentered on the actual upper end of its long strut. The part offset and child cube offsets are shifted together, keeping the resting model in the same position while making hip rotation act from the correct joint instead of an arbitrary Blockbench group origin.
- Knee and ankle rotate in opposition during lift-off and landing. Small mechanical hubs cover the new hinge points.
- The gait now uses an alternating three-leg support pattern (left-front/right-middle/left-rear, then the opposite trio), a near-linear planted sweep, an eased lifted recovery arc, delayed knee folding and ankle counter-rotation against both hip and knee motion.
- Hip swing starts at the real top joint of each strut; side splay is controlled separately. The chassis shifts its pitch and roll subtly toward the currently planted support triangle instead of bouncing like a horse.
- While rendering, each foot samples real collision-shape tops around its actual sole center. It can adapt to uneven blocks, logs and leaf-canopy collision surfaces up to about 7.5 blocks above the entity's foot plane. The leg folds at the hip and knee, shifts the ankle, and repositions the sole rather than simply stretching the last segment. Samples are cached for three game ticks to limit client cost.
- The six surface contacts are sampled every three game ticks and smoothly interpolated on render frames. Raised tree surfaces are scored by reachability and height so the nearest plausible branch wins instead of the highest leaf layer.
- The chassis makes small pitch/roll corrections from the three planted foot heights, allowing it to lean with a sloped ridge or uneven supports. The planted phase is longer and the stride is slower and shorter for a heavier, more deliberate walk.
- Ground navigation can step up to 1.75 blocks to clear roots and ordinary ledges. This helps on rough terrain but is not a full body-climbing pathfinder: Minecraft navigation still chooses the route, so the body does not yet autonomously traverse whole tree canopies.

## Player search and patrol
- When no player is nearby, it chooses long patrol destinations through loaded terrain.
- It detects and follows the nearest non-spectating player within 144 horizontal blocks, approaching from behind and stopping roughly 12 blocks away.
- Player searching and patrol happen only while the entity's chunk is loaded; Minecraft does not tick entities across unloaded chunks or teleport them across the world.

## Model skeleton
- Uses the exact user-supplied \`model-source/exxe.bbmodel\` with 112 cube elements and 13 groups.
- The redundant \`bone5\` wrapper is flattened into the torso because both pivots and rotations are identical.
- The six legs gain procedural knee and ankle bones at build time; all other model geometry and material atlas generation remain in place.

## Mechanical sounds
- Original sound design is generated during the build. The step now layers a deep sub-bass ground shock, a low steel-body resonance, several metallic plate modes, a short initial crack and a long mechanical rumble. Step playback is louder and lower-pitched; no copyrighted film recording is included.

## Visceral compatibility
- The entity inherits from \`IronGolem\` so material systems can identify it as a golem, but the entity remains corpse/ragdoll enabled.
- To suppress blood, set the head, body and all six legs to \`Metal\` in Visceral's \`K → Mobs and weapons\` screen. On old profiles, also turn off \`Limb loss\` and \`Dismemberment\` if previously enabled.

## Build
GitHub Actions runs \`gradle --no-daemon build\` on Java 17 and uploads \`Alien-Hexapod-1.2.9\`.
