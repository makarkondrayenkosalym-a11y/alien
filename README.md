# Alien Tripod Stalker — Forge 1.20.1

**Version:** 3.1.2

## 3.1.2 — Ground-reachable leg rig
- Recalibrated the model root against the three actual rotated Blockbench beam endpoints. The prior root offset placed the hips about 14.7 blocks beyond the full leg-chain reach, so stance IK had to clamp feet above their ground anchors.
- Lowered the entire rig by about 14.7 blocks relative to the entity origin. The three beam endpoints now sit within roughly half a block of the ground plane before IK correction, giving the joints enough reach to plant all feet.
- Updated render gait scaling to honor the 1.32× pursuit ceiling from 3.1.1.

## 3.1.1 — Long-distance film gait
- Increased the planted sweep from 24 to 30 blocks, the toe lift from 4.2 to 5 blocks and the outward recovery arc from 2.8 to 3.3 blocks. The leg now reaches farther before the chassis is pulled after it.
- Raised the far-pursuit gait ceiling from 1.18× to 1.32× and spread the distance ramp across 24–160 blocks, so a distant target produces a committed long march rather than an early, barely noticeable speed increase.
- The support-driven chassis solver now permits a small reverse correction and a wider lateral pull. During turns, the upper tower can settle over the two planted supports instead of only accepting forward motion.
- Preserved the 160-tick base cycle, synchronized world-space foot contacts, collision-checked landings and the approximately 81-block rig.

## 3.1.0 — Loaded-foot balance and asymmetric recovery
- Chassis lean, roll, pitch and terrain balance now use the exact server-published positions of the two planted feet, including their real fore/aft stride offsets and height differences.
- The swing lift now gathers the toe early and lowers it over a longer arc, with smooth acceleration at lift-off, the top and touchdown.
- Client surface searches are centered on each server-published foot height and scan down to the same 3.375-block limit as the server, preserving terrain slope and height response when a foot plants below the chassis.
- The hock folds more deeply while the foot is airborne, then releases for a deliberate ground plant.

## 3.0.9 — Film-weight gait and authoritative foot contacts
- The server now synchronizes all three planted world-space foot anchors. Client IK uses those exact contacts rather than re-guessing a different block with a local raycast.
- The chassis is primarily pulled by the two planted supports. The independent ground stepper is retained only as a collision-checked recovery path when support motion is unavailable.
- Restored a longer 24-block planted sweep, raised the recovery arc to 4.2 blocks and widened its lateral reach to 2.8 blocks. The full three-leg cycle now takes 160 ticks for a heavier, more deliberate pace.
- Increased the hock fold through mid-swing so the leg visibly gathers underneath before reaching down to plant.

## 3.0.8 — Corrected rear-leg IK joint coordinate frames
- Corrected the inverse-kinematics coordinate chain: the authored hip rotation is no longer applied a second time when solving the knee and hock directions. This specifically fixes the large neutral rotation on the rear `bone6` limb, which previously skewed its lower joints and could leave the foot unable to reach the ground.
- Preserved the world-space ground contact target, all three articulated limbs, the original colossal scale and the 3.0.7 synchronized swing timing.

## 3.0.7 — Synchronized swing timing and softer steps
- The server now synchronizes the active leg's exact swing progress. Client IK, toe lift, reach and hock articulation use that same progress instead of mixing the swing flag with an independently interpolated phase.
- Shortened the planted sweep from 24 to 18 blocks, reduced toe lift from 4 to 2.5 blocks and softened the lateral recovery arc.
- Changed toe lift to a squared-sine profile with zero vertical speed at take-off and touchdown, reducing abrupt foot snaps.
- Preserved ground-first support selection, conservative contact heights, route-driven chassis steps, the 120-tick cycle, terrain-aware balance and the colossal three-legged rig.
- Forge 1.20.1 / 47.2.0 / Java 17. CI build and live-game animation testing are required.

## Three-leg surface gait (current 3.1.x rig)
- The exact Blockbench rig has three active mechanical legs: bone10, bone6 and bone11. There are no hidden spare support legs.
- One leg at most is in recovery at a time; the other two remain planted on sampled collision surfaces. The 70% stance / 30% swing split and 120-degree phase spacing guarantee non-overlapping swing windows.
- The travelling wave uses a 30-block planted sweep, 5-block toe lift, 3.3-block outward recovery arc and 160-tick base cycle.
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
GitHub Actions runs \`gradle --no-daemon build\` on Java 17 and uploads \`Alien-Hexapod-3.1.1\`.
