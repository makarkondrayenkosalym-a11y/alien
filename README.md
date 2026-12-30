# Alien Tripod Stalker — Forge 1.20.1

**Version:** 3.0.1

## 3.0.1 — Server-authoritative leg animation and continuous gait
- The client now renders a lifted leg only when the server's synchronized active-leg marker says that exact leg is swinging. A locally interpolated gait phase can no longer leave the wrong foot visibly raised after the server has landed it or stopped.
- The support-line and individual-leg pose use that same authoritative marker, so idle is rendered as three grounded legs instead of three locally predicted phase states.
- Adjusted the travelling wave to a 72% planted / 28% recovery split. With the three leg phases 120 degrees apart, the recovery windows cannot overlap; the all-three-feet-down transfer gap is shortened from 34% to 16% of the cycle, making the march more continuous without sacrificing the two-foot minimum support.

## 3.0.0 — 81-block colossal scale, heavier stride and stability
- Enlarged the original Blockbench rig from 18× to 20.25×: approximately 81 blocks tall, with matching 27×81-block entity bounds, a taller sensor origin and a larger render shadow/culling envelope.
- Centralized model, foot, entity, sensor, pursuit and combat dimensions in one shared scale definition so client geometry and server traversal cannot silently drift apart.
- Expanded the planted sweep from 50 to 56.25 blocks, increased the recovery lift from 6.80 to 7.65 blocks and widened the outward recovery arc to 3.10 blocks. The travelling wave now takes 300 ticks, making the larger stride feel slower and more deliberate.
- Increased the surface route's supported step envelope, server landing-surface search radius/height window and client contact sampler together, while keeping the central chassis clearance proportional to the larger model. Surface queries still require loaded collision shapes; no chunk is force-loaded and unsupported foot plants remain invalid.
- Increased footfall impact reach to 17.44 blocks and strengthened the mass-transfer shockwave; the foot still damages only living targets around a confirmed landing point.
- Extended heat-ray range to 126 blocks and enlarged its effective beam radius in proportion to the new sensor scale.
- Replaced the renderer's ID-keyed terrain cache with weak entity keys, preventing stale pose reuse when entity IDs are recycled and allowing despawned tripod caches to be collected.
- Fixed the raised-foot freeze when surface-route search or the direct-ground fallback fails: the walker now continues only the already-started recovery until the foot lands on its verified target (or returns to its last valid support), then freezes in the three-feet-down support window. Idle is entered from the authoritative per-leg swing state and clears the replicated swing marker, so a client cannot retain a lifted leg pose.
- Forge 1.20.1 / 47.2.0 / Java 17. The source and CI build are checked; a live in-game animation test is still required.

## 2.9.0 — Three-dimensional stride and tower inertia
- Added a wide outward sweep to the moving feet: both outer legs arc sideways during recovery and return to their exact sampled landing points. The small forward leg offset keeps the tripod's three-point silhouette asymmetric.
- The same side-arc function drives server world-space foot anchors and client FABRIK targets; the visual arc does not change the confirmed support surface or footfall damage point.
- Added render-side turn inertia: the 72-block upper tower counter-rolls and counter-rotates slightly behind the chassis during hard turns, while the sensor lags independently. This is visual-only and does not alter server navigation or collision.
- Corrected scale comments to match the 18×, approximately 72-block rig.

## 2.8.0 — Heavier cinematic gait
- Expanded the planted-foot sweep from 46 to 50 blocks and the recovery lift from 5.70 to 6.80 blocks, while retaining the slow 280-tick three-leg travelling wave.
- Reworked the shared server/client swing curve into distinct phases: delayed toe lift while the knee folds, long forward extension, a suspended high hold, and a faster final drop onto a confirmed surface.
- Added a visible weight-transfer preload before a leg leaves the ground, stronger chassis compression on footfall, and a delayed damped rebound after impact.
- Server world-space anchors and client FABRIK IK use the same reach/lift curves, keeping the longer cinematic step synchronized with real support contacts.

## 2.7.0 — Heat-ray combat and destructive impacts
- Added a long-range thermal lance fired from the elevated sensor: the tripod visibly telegraphs a 48-tick charge, then sustains the beam for 18 ticks.
- The server traces the beam against real block collision, damages living targets caught along its 2.65-block radius, ignites them and applies three heavy damage pulses during one firing sequence.
- Each impact pulse can scorch a bounded patch of ordinary terrain and construction blocks (logs, leaves, planks, wool, stone, brick, glass, sand and ice). Block entities, unbreakable blocks and unloaded chunks are excluded; the impact is capped at 36 destroyed blocks per pulse.
- Close combat remains dangerous: confirmed foot plants now deliver a wider 15.5-block shockwave with heavier damage and knockback. Distant targets face the heat ray; nearby targets face the advancing feet.
- Heat-ray state and charge progress are synchronized for future client-side sensor/weapon animation. The ray, damage and terrain changes are authoritative on the server.
- The sensor braces and recoils during charge/fire, while two new original synthesized sounds provide a rising power-up and sustained thermal-beam roar; both OGG files are generated during the Gradle build.

## 2.6.0 — Heavier cinematic motion and sensor tracking
- Kept the 72-block three-leg silhouette and expanded the landing response: the central tower now visibly compresses and recoils harder on confirmed foot plants instead of bobbing continuously.
- Increased the upper sensor's independent pitch/yaw travel and added slower layered scan motion, so it searches the horizon and tracks a target without the entire chassis having to turn.
- Increased delayed hock/knee folding during obstacle clearance and recovery, emphasizing the long mechanical reach while preserving the rigid multi-joint IK chain and planted-foot contacts.
- All changes are client animation tuning; server-authoritative foot anchors, surface navigation, collision bounds and damage remain synchronized with the existing 2.5.0 implementation.

## 2.5.0 — 72-block cinematic scale
- Enlarged the original three-leg Blockbench rig from 15× to 18×: approximately 72 blocks tall, with matching 24×72-block registered bounds and expanded render culling/shadow coverage.
- Increased the planted-foot sweep to 46 blocks and the recovery lift to 5.70 blocks. The longer reach is still driven by the same slow, synchronized 280-tick gait and confirmed surface contacts.
- Expanded vertical surface-route tolerance to 13 blocks up / 12 down, with wider sampling around the enlarged feet. The walker still queries loaded terrain only and refuses unsupported landings.
- Increased the stomp shockwave footprint and dust volume to match the machine's new mass; the original user-authored model and three-leg silhouette remain intact.

## 2.4.0 — Colossal film-scale pass
- Enlarged the original three-leg model from 12× to 15×: approximately 60 blocks tall, with a 20×60-block registered body volume and matching culling/shadow dimensions.
- Expanded the planted sweep from 32 to 40 blocks and the controlled recovery lift from 3.80 to 4.75 blocks; the gait cycle is slower (280 ticks) so the increased stride still reads as a deliberate heavy machine rather than a fast insect.
- Increased the surface route's vertical tolerance and foot-contact search range to match the longer struts, without force-loading chunks or inventing unsupported landing points.
- Strengthened body compression, delayed recoil and the sensor's slow independent search movement. Footfalls now throw a wider dust burst and deliver a stronger ground shock.

## Game setup
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Spawn command: \`/summon alien:tripod\`
- Adds the missing inventory model for the tripod spawn egg, using the vanilla spawn-egg template.
- The entity inherits from Minecraft's \`IronGolem\` class and uses \`MobCategory.MISC\`.
- Visual model scale: 20.25×. The rendered walker is roughly 81 blocks tall. Its registered selection bounds are 27 blocks wide × 81 blocks tall, and the render culling region is expanded around the long reaching feet.

## Articulated movement
- The supplied exxxe.bbmodel contains exactly three articulated leg groups. Each receives four rigid beam sections and a hip → knee → hock → ankle hierarchy, with an independently animated second knee joint.
- Registered Forge's normal entity-gravity attribute (0.08) in the custom attribute supplier; this prevents the null-gravity ticking crash on Forge 1.20.1.
- The original long metallic beam in each leg is split into four continuous rigid pieces. The split pivots are calculated through the beam's original Blockbench rotation, so the neutral pose preserves the uploaded model's geometry.
- Each leg's root pivot is recentered on the actual upper end of its long strut. The part offset and child cube offsets are shifted together, keeping the resting model in the same position while making hip rotation act from the correct joint instead of an arbitrary Blockbench group origin.
- Knee and ankle rotate in opposition during lift-off and landing. Small mechanical hubs cover the new hinge points.
- The current film-style gait uses three active legs in a 120-degree travelling wave, with a long planted sweep, a high lifted recovery arc, delayed knee folding and ankle counter-rotation against both hip and knee motion.
- Hip swing starts at the real top joint of each strut; side splay is controlled separately. The chassis transfers its weight onto the two planted feet while the third leg reaches, and the foot IK keeps each sole anchored.
- While rendering, each foot samples real collision-shape tops around its actual sole center. It can adapt to uneven blocks, logs and leaf-canopy collision surfaces up to about 14.6 blocks above the entity's foot plane. The vertical scan, contact radius, offset clamp and four-point slope probe scale with the 20.25× rig. The leg folds at the hip and knee, shifts the ankle, and repositions the sole rather than simply stretching the last segment. Samples are cached for three game ticks to limit client cost.
- A dedicated 3D surface graph searches loaded block collision tops, including ordinary terrain, logs and leaves. The pathfinder can link connected surfaces with rises up to 14.5 blocks and drops up to 13.5 blocks; it prefers safe clearances for the scaled service chassis and does not load new chunks.
- Locomotion is driven by three persistent world-space foot anchors. Two planted legs hold the chassis while the third lifts, reaches forward, samples a real collision top and locks onto it before the next leg begins its swing.
- The body position is calculated from the two planted world-space supports rather than being moved by vanilla ground navigation. It follows the height of the supports gradually, allowing actual traversal up connected trunks/branches and down onto lower surfaces when a reachable top exists.
- The gait clock is synchronized from server to client, so the rendered lift/plant timing follows the actual body traversal instead of relying on a separate limb-swing estimate.
- Client-side leg pose uses a three-link FABRIK solver for hip, knee and hock, then counter-rotates the ankle against the sampled contact normal. All four rigid beam sections keep their authored lengths; the sole stays at its planted world-space point instead of stretching a segment.
- A four-point surface-height probe estimates the contact slope around the sole. The ankle rotates the final segment to sit flush on uneven tops, while the knee bends outward to preserve a clear mechanical fold.
- The central chassis path-clearance probe and planted feet can pass through leaf volumes. This is a surface-top climber, not a magnetic wall crawler: it does not yet walk upside-down or cling to arbitrary vertical faces, and gaps wider than a leg's reach still require a route around.

## Foot-to-world interaction
- Every completed server-side foot placement produces a ground-contact debris burst using the actual support block's particle state.
- The contact patch clears fragile vegetation (flowers, saplings, tall grass, ferns, dead bushes and vines) across a broad 5×5 footprint; sturdy blocks, logs, leaves, buildings and block entities remain untouched. It does not break the supporting block, logs, leaves, stone, buildings or block entities.
- A planted foot now delivers heavy stomp damage (58 at the center, falling to 30 near the edge) and radial knockback to living entities within a 17.44-block radius. Each confirmed plant also sends a broad cloud/impact particle burst and clears fragile growth under its sole. The strike is centered on the exact world-space sole contact, not the containing block center. Failed surface probes cannot emit fake impacts or damage. When a player is within the leg's practical strike envelope (up to 23.91 blocks from the support body), the next swinging leg predicts a short movement lead and targets the player's sampled ground position; the client receives the same exact start and landing point from the server.
- The 2.3.0 gait kept a 32-block sweep, a brief knee-loading pause, a long extension and a late controlled drop. In 2.4.0 the complete rig grows to 15× (about 60 blocks tall), the stride expands to 40 blocks and the lifted sole reaches 4.75 blocks. Server foot anchors and client model offsets both use the same 15× scale. The tower now transfers more mass into each landing, settles lower and recoils with a heavier delayed response; the top sensor performs a slower, wider independent scan.
- Footstep reactions are tied to the same planted-foot cycle used by the surface walker, rather than a separate cosmetic animation timer.

## Multi-joint cinematic leg rig
- The original long beam on each authored leg is cut at three mechanically aligned pivots. The four beam sections preserve the exact authored Blockbench silhouette in the neutral pose.
- Each leg now has a hip, primary knee, secondary knee/hock and ankle pivot; the added hock has its own bearing collar and moves as a true child joint.
- The contact solver uses a three-link FABRIK chain so the hip, both knees and ankle respond together to the world-space planted-foot anchor without stretching the struts.
- The final ankle segment counter-rotates against the sampled ground normal to keep the sole planted on slopes, stairs and irregular collision shapes.
- Swing feet rise through a 7.65-block eased recovery arc, giving the machine a high, deliberate heavy step.
- The three-leg travelling wave remains synchronized with the server gait phase; unsupported landing points are never invented. The swing toe pauses briefly at lift-off, extends during the middle of recovery and completes its downward plant before the next support phase.

## Independent sensor tracking and heavy turning
- The upper sensor now tracks the selected player or nearby point independently from the chassis heading; the body no longer forces the head back to its own yaw every movement tick.
- Sensor pitch travel is widened to follow targets at ground level from the elevated tower.
- Chassis yaw is limited to 1.45 degrees per tick so a colossal walker turns deliberately rather than snapping like a small mob.

## Pursuit and collision bounds
- The player-follow goal calculates its approach point from the direction between the walker and the player, not from the player's look vector. It refreshes its destination and closes to a 16.31-block body stand-off; the 56.25-block planted sweep lets the leading sole reach farther ahead, while player-directed strikes remain clamped to the rigid rig's practical 23.91-block envelope.
- If the 3D surface graph temporarily cannot connect the current position to the destination, the walker attempts a slow ground-following step. Every fallback step requires a sampled collision surface, a small height change and a clear central chassis; it will not cross gaps, solid walls or unloaded chunks.
- Entity dimensions are 27 × 81 blocks, the render culling region is expanded around the extended legs, and the renderer shadow radius is enlarged for the cinematic scale.

## Combat compatibility
- The custom attribute set now includes armor toughness (10.0) as well as armor. This prevents damage handlers in combat integrations from throwing `Can't find attribute minecraft:generic.armor_toughness` when the tripod is hit by melee weapons or TaCZ projectiles.
- The spawn egg has an explicit `minecraft:item/template_spawn_egg` model, removing the missing-model warning for `alien:tripod_spawn_egg`.
## Dedicated three-leg Blockbench rig (1.7.0)
- The new model has only three leg groups: bone10, bone6 and bone11. All three are rendered and used by locomotion; there are no decorative/hidden spare legs.
- Only one of the three legs swings at a time. The other two carry the chassis while the lifted leg reaches forward and plants on a sampled collision surface.
- Each foot stays planted for 78% of the gait cycle; the three active phases are spaced 120 degrees apart, so the swing windows never overlap.
- The 1.7.0 baseline used a 19-block planted sweep; the film-scale 2.2.0 rig now uses 32 blocks, with each foot reaching up to 9.5 blocks ahead before it plants; the foot lifts through a 3.25-block recovery arc.
- Horizontal body movement is resolved mostly along the walker's facing direction, with only a small lateral correction for uneven terrain. This removes sideways support-centroid drift instead of allowing the chassis to skate across the ground.
- The chassis leans toward the measured two-foot support centroid, compresses on each landing and rebounds only slightly. Broad aquatic sway was removed so the machine reads as a heavy engine walking from one planted leg to the next.
- Server support calculations use the two remaining planted world-space feet when solving the next body position and the next landing target.
- The film-scale 2.2.0 pursuit cadence is deliberately slower than the 1.7.0 baseline: distant pursuit speeds up the one-by-one wave, close approach slows it, and sharp turns reduce cadence.
- Client animation, collision-surface sampling and server gait share the same three active legs, 120-degree phase offsets and 78% stance interval.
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
GitHub Actions runs \`gradle --no-daemon build\` on Java 17 and uploads \`Alien-Hexapod-3.0.1\`.
