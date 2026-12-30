# Alien Tripod Stalker — Forge 1.20.1

**Version:** 3.0.5

## 3.0.5 — Route-driven chassis movement and adaptive footing
- The gait runs at 120 ticks, with a 24-block planted sweep and 4-block toe lift. Each recovery follows a continuous lift-reach-plant arc.
- On ordinary ground, the chassis advances toward the actual route waypoint using short steps validated against loaded collision surfaces. Forward travel no longer depends on the support-centroid estimate.
- Ground probes progressively shorten near uneven edges and obstacles. If the surface graph cannot connect a route, the same validated stepper is used as a fallback.
- The original support-driven movement remains available for genuine vertical transitions such as trunks and raised terrain.
- Foot anchors, collision checks, terrain-aware balance and the colossal three-legged rig are retained.
- Forge 1.20.1 / 47.2.0 / Java 17. CI build and live-game animation testing are required.

## Three-leg surface gait (current 3.0.x rig)
- The exact Blockbench rig has three active mechanical legs: bone10, bone6 and bone11. There are no hidden spare support legs.
- One leg at most is in recovery at a time; the other two remain planted on sampled collision surfaces. The 70% stance / 30% swing split and 120-degree phase spacing guarantee non-overlapping swing windows.
- The travelling wave uses a 24-block planted sweep, 4-block toe lift, 3.10-block outward recovery arc and 120-tick base cycle.
- Server world-space anchors determine the real landing points and footfall effects. Surface queries inspect loaded collision shapes only; unsupported landings are rejected and chunks are never force-loaded.
- Client FABRIK solves the four-part mechanical strut to the same synchronized foot anchor. The sole aligns to sampled slopes, while the chassis balances over the two actual support contacts.
- The support centroid includes terrain-contact offsets and is eased over time. Chassis lean, pitch and fore/aft weight transfer now respond to the real contact points rather than only the neutral model pivots.
## Player search and patrol
- When no player is nearby, it chooses long patrol destinations through loaded terrain.
- It detects and pursues the nearest non-spectating player within 216 blocks, moving toward the player's actual position and stopping roughly 16.31 horizontal blocks away; player facing direction no longer sends the walker behind the player.
- Player searching and patrol happen only while the entity's chunk is loaded; Minecraft does not tick entities across unloaded chunks or teleport them across the world.

## Model skeleton
- Uses the exact user-supplied \`model-source/exxxe.bbmodel\` with 93 cube elements and 10 groups.
- The redundant \`bone5\` wrapper is flattened into the torso because both pivots and rotations are identical.
- The three visible legs use procedural knee and ankle bones at build time; all other model geometry and material atlas generation remain in place.

## Mechanical sounds
- Original sound design is generated during the build. The step now layers a deep sub-bass ground shock, a low steel-body resonance, several metallic plate modes, a short initial crack and a long mechanical rumble. Step playback is louder and lower-pitched; no copyrighted film recording is included.

## Visceral compatibility
- The entity inherits from \`IronGolem\` so material systems can identify it as a golem, but the entity remains corpse/ragdoll enabled.
- To suppress blood, set the head, body and all three active legs to \`Metal\` in Visceral's \`K → Mobs and weapons\` screen. On old profiles, also turn off \`Limb loss\` and \`Dismemberment\` if previously enabled.

## Build
GitHub Actions runs \`gradle --no-daemon build\` on Java 17 and uploads \`Alien-Hexapod-3.0.5\`.
