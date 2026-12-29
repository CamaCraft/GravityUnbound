# Gravity Unbound Changelog (formerly GravityVS)

## 2.0.0.15 (2026-12-28)

- Bees, parrots, allays and everything else that flies stay in the air on moons and planets with their own gravity. They were pulled to the ground, or drifted into the sky where Ad Astra provides the gravity.
- On such worlds, standing next to a plated wall no longer pulls you toward it, tilted ships and their seats no longer tilt you, and gravity potions work.
- The fix for the server crash with players on moving Valkyrien Skies ships is part of Camafy now. Needs Camafy 0.1.170 or newer.
- Items and experience orbs no longer sink into the floor or a wall when their gravity turns, and orbs on a ceiling fly to you instead of away.
- Parked cars and other loose things no longer slip off the plating of very fast ships.
- Players on plating are no longer thrown off now and then when a fast ship brakes hard, or when their connection is slow.
- Players with a slow connection are no longer put back now and then on very fast ships, or on ones that jerk back and forth.
- Gravity Increase, Gravity Decrease and Reverse Gravity have their icons back.
- Removed the leftover files of Dense Gravity Plating, a block that no longer exists.

## 2.0.0.14 (2026-12-23)

- Standing on plating in a ship's cabin no longer throws you back and hurts you when the ship stops or turns around.

## 2.0.0.13 (2026-12-06)

- Plating on fast ships and on tiny ships in space keeps its hold on you.
- Getting hurt or knocked back on a wall or ceiling no longer flings you away when CoFH Core is installed.

## 2.0.0.12 (2026-12-05)

- Ships with hundreds of plates no longer slow down the client.

## 2.0.0.11 (2026-11-27)

- The settings screens of plating, gravity cores and normalizers fit on every screen. They scroll if they have to.

## 2.0.0.10 (2026-11-17)

- Happy ghasts in gravity fields work with Vanilla Backport 1.2.

## 2.0.0.9 (2026-11-12)

- The server also refuses moves through walls beside and on ships, and moves that are too far for one tick.

## 2.0.0.8 (2026-11-12)

- Modified clients can no longer walk through walls near gravity fields.

## 2.0.0.6 — 2026-10-30

- Planets and moons pull and turn players, mobs and items when the "Genesis x Ad Astra" add-on is installed.

## 2.0.0.5 — 2026-10-26

- Mobs that stand upside down are pushed away from you, not toward you.

## Unreleased (2.0.0-dev) — 2026-10-24 (gravity in space)

- The sun, planets and moons of VS Genesis pull players, mobs, items and ships in space. Server options: `celestialGravity`, `celestialGravityAffectsShips`.
- A planet doesn't pull you back right after takeoff. Server options: `celestialDepartureGraceSeconds`, `celestialDepartureClearFactor`, `celestialDepartureRampSeconds`.
- Worlds that belong to a Genesis body have its gravity on the ground. Server option: `celestialSurfaceGravity`.
- New command: `/gravity celestial` tells what pulls you.

## Unreleased (2.0.0-dev) — 2026-10-23 (idle mobs)

- Mobs with normal gravity cost less server time.

## Unreleased (2.0.0-dev) — 2026-10-17 (idle mobs)

- Mobs with normal gravity cost far less server time. Server option: `idleEntityFastPaths`.

## Unreleased (2.0.0-dev) — 2026-10-13 (gravity cores on ships)

- A gravity core on a ship is no longer dragged into the ground by the ships it holds.
- Pasting a schematic with a gravity core no longer freezes the world.
- A gravity core on a ship over the sea no longer lags the server. Server option: `shipFluidWakeBudget`.
- VMod schematics no longer copy every ship a gravity field holds. Server option: `vmodSchematicsSkipFieldContacts`.

## Unreleased (2.0.0-dev) — 2026-10-10 (gravity cores on ships)

- A gravity field keeps hold of its ships when the server lags.
- A ship with a gravity core falls together with the ships it holds. Server option: `shipFieldsCarryWeight`.
- Create contraptions are no longer drawn half black.

## Unreleased (2.0.0-dev) — 2026-10-04 (gravity cores on ships)

- A gravity core on a ship no longer lags the server when many other ships are around.

## Unreleased (2.0.0-dev) — 2026-10-03 (leaving a field in a car)

- Driving out of a gravity field no longer makes the car and the camera flick around.

## Unreleased (2.0.0-dev) — 2026-10-02, evening (plating on new ships)

- Plating on a freshly assembled ship works for every player.

## Unreleased (2.0.0-dev) — 2026-10-02, afternoon (cars on rolling ships)

- A car parked on a ship that rolls over no longer flips around.

## Unreleased (2.0.0-dev) — 2026-10-02, later (cars in space)

- A car on a plated ship in space no longer turns around and floats off.

## Unreleased (2.0.0-dev) — 2026-10-02 (liquids in plating)

- Plating can hold the liquids of other mods, such as Flow Fun, as well as water and lava.

## Unreleased (2.0.0-dev) — 2026-10-01, later (cars on rotors)

- Field visualization also shows with Fabulous graphics.
- Riding a car on a fast rotor no longer shakes the camera or turns you away from the car's front.

## Unreleased (2.0.0-dev) — 2026-10-01 (cars on turning ships)

- Cars keep their heading on ships that roll and pitch.
- Entities held by another mod, such as Physgun Unbound, are left alone by gravity fields.
- A creative flyer who leaves a moving ship's field is let go sooner.
- An entity in another gravity casts its shadow on the ship it stands on.

## Unreleased (2.0.0-dev) — 2026-09-30 (cars on turning ships)

- Cars, boats and minecarts on plating stay put on ships that spin and move fast.
- The driver's camera no longer wobbles on a moving ship.

## Unreleased (2.0.0-dev) — 2026-09-30 (server crash)

- Fixed a server crash with players or cars on fast ships.
- The camera no longer stutters in a room of a fast ship.
- Hitboxes (F3+B) are no longer drawn over the inventory's player model.
- Flow Fun's liquids follow gravity fields.

## Unreleased (2.0.0-dev) — 2026-09-29 (walking on spinning ships)

- Walking on a fast-spinning ship's plating goes where you look, and the camera no longer zigzags.
- Plating and Surface Cling keep working after you change dimension.

## Unreleased (2.0.0-dev) — 2026-09-29 (body turn)

- Your body no longer swings from side to side while you walk on a spinning ship.

## Unreleased (2.0.0-dev) — 2026-09-28 (plating)

- You no longer slide off plating on tilted ships when VLib is installed.
- Plating placed by commands, schematics or structures works for every player.

## Unreleased (2.0.0-dev) — 2026-09-27 (zero gravity)

- Fields in VS Genesis's space pull items, minecarts, TNT and projectiles as hard as anywhere else.
- Falling blocks, XP orbs and minecarts on slopes follow Ad Astra's low gravity.

## Unreleased (2.0.0-dev) — 2026-09-27 (standing on ships)

- Plating and Surface Cling boots hold you in place when a ship stops or swerves with Full Stop installed.

## Unreleased (2.0.0-dev) — 2026-09-27 (Vanilla Backport)

- You can stand on boats, minecarts, shulkers and happy ghasts in any gravity.
- Happy ghasts in gravity fields move smoothly for other players.

## Unreleased (2.0.0-dev) — 2026-09-26 (compatibility)

- Fishing lines in other gravity keep what other mods change about them, such as Nice Catch.
- Liquids in gravity fields keep Colorful Lighting's colors.
- A gravity flip no longer counts as an impact for Full Stop.

## Unreleased (2.0.0-dev) — 2026-09-25 (players in ship fields)

- Other players no longer freeze on your screen when they enter a ship's gravity field.

## Unreleased (2.0.0-dev) — 2026-09-17 (vehicles at edges)

- Driving a boat or car around the edges of a gravity-core cube keeps its heading.
- Riders sit on their mount in any gravity.
- A vehicle no longer stays tilted after the plating under it is gone.
- You fall as soon as you walk off the end of plating.

## Unreleased (2.0.0-dev) — 2026-09-16 (leaving a field)

- Getting off a vehicle outside a field no longer pulls you back into it.
- Players and vehicles that leave a wall's field no longer get stuck in the wall.

## Unreleased (2.0.0-dev) — 2026-09-12 (physgun, projectiles, gliding)

- A ship held with VMod's physgun turns with you in any gravity.
- Arrows and thrown items no longer drift upward in a field.
- Gliding past a plated wall no longer turns you onto it.

## Unreleased (2.0.0-dev) — 2026-09-05 (gliding, fishing, building on ships)

- Elytra flight can start inside a ship's field.
- Fishing rods cast where you aim. Boats float on every side of a water cube.
- Stairs, slabs and other directional blocks place correctly on ships.
- Minecarts stay on sticky rails on walls and ceilings.

## Unreleased (2.0.0-dev) — 2026-09-05 (projectiles, slime, boots, boats)

- Boats float and projectiles fly smoothly in gravity fields.
- Knockback and slime bounces work on walls and ceilings.
- Surface Cling lets go when you take off the boots or walk off an edge.
- Stairs, slabs and trapdoors take the half you mean when you stand on a ceiling.

## Unreleased (2.0.0-dev) — 2026-09-05 (Full Stop)

- Full Stop's impact damage works inside gravity fields.
- New API: `GravityChangerAPI.getUpVector`, `movementToWorld` and `worldToMovement`.

## Unreleased (2.0.0-dev) — 2026-09-04 (water, ships and field settings)

- Fields pull Valkyrien Skies ships. Server options: `gravityCoreAffectsShips`, `gravityPlatingAffectsShips`, `shipFieldDamping`.
- New Affects section in the settings screen: players, mobs, objects, particles, fluids and ships.
- New setting World Gravity: a field replaces the dimension's gravity or adds to it.
- Fields move still water, also from a ship, and liquids flow in Ad Astra's orbits. Server option: `shipFieldsAffectWorldFluids`.

## Unreleased (2.0.0-dev) — 2026-09-04 (plated cubes, particles)

- Walking around a plated cube in the world no longer throws you back.
- Smoke, leaves and other particles move along the field's down.
- The limbs of players resized with Pehkui swing on every face.

## Unreleased (2.0.0-dev) — 2026-09-04 (smoother camera, drops)

- The camera no longer stutters when you land on a ship's gravity core or fly around it.
- Wall jumps with WallJump Unbound keep you on the surface. New API: `GravityChangerAPI.sustainHeldSurface`.
- Items dropped on ships go where you throw them.

## Unreleased (2.0.0-dev) — 2026-09-04 (seats, edges, small players)

- Gravity flips and spinning ships no longer drop the frame rate.
- In a seat on a ship with a field, down is the seat's down.
- Gravity fields work in Ad Astra's dimensions, its orbits included.
- Players shrunk by Pehkui or VS Genesis climb slabs and stairs again.

## Unreleased (2.0.0-dev) — 2026-09-02 (Surface Cling, particles)

- Surface Cling only acts with a surface in reach, and a jump releases it.
- The block outline no longer hops between blocks on a spinning ship.
- You no longer drop into the crawling pose on rotating ships.
- Particles fall along gravity fields. Server option: `gravityAffectsParticles`.

## Unreleased (2.0.0-dev) — 2026-09-02 (new enchantment, doorways)

- New boots enchantment Surface Cling: walk up walls, across ceilings and around ships.
- Gravity plating connects across doors, trapdoors and fence gates.
- Your hand and body hold still on rotating ships.

## Unreleased (2.0.0-dev) — 2026-09-02 (riding rotating ships)

- Riding a rotating ship is smooth on every side of it.
- Flying inside a spinning ship's field keeps you with the ship.
- Walking off plating releases you again.

## Unreleased (2.0.0-dev) — 2026-08-22 (pull and stutter)

- Plating in zero gravity no longer slams you down.
- Standing on the wall of a rotating ship no longer stutters.

## Unreleased (2.0.0-dev) — 2026-08-22 (smoother flight)

- Jumping and flying around a ship's gravity core is smoother.

## Unreleased (2.0.0-dev) — 2026-08-22 (jumps)

- The camera no longer jitters on spinning ships.
- A jump on plating no longer lets go of it.

## Unreleased (2.0.0-dev) — 2026-08-22 (landings)

- Landing on a gravity core's face turns the camera smoothly.
- Your view turns with a rolling ship.

## Unreleased (2.0.0-dev) — 2026-08-22 (camera on ships)

- The camera follows the face you stand on, also around a ship's gravity core.

## Unreleased (2.0.0-dev) — 2026-08-22 (gravity cores in space)

- Gravity cores pull players in VS Genesis's space.

## Unreleased (2.0.0-dev) — 2026-08-22 (small players)

- Small players snap to surfaces, climb steps and jump correctly in gravity fields.

## Unreleased (2.0.0-dev) — 2026-08-22 (zero-gravity dimensions)

- Fields pull with full strength in dimensions without gravity.

## Unreleased (2.0.0-dev) — 2026-08-22 (field size on scaled ships)

- A gravity core's field scales with the size of its ship.

## Unreleased (2.0.0-dev) — 2026-08-22 (collision with scaled ships)

- Scaled-down ships are solid.
- Players resized with Pehkui have a matching collision shape.

## Unreleased (2.0.0-dev) — 2026-08-22 (documentation)

- Documentation only.

## Unreleased (2.0.0-dev) — 2026-08-22 (server lag)

- Worlds with many plates and flowing water lag far less.

## Unreleased (2.0.0-dev) — 2026-08-21 (server lag)

- Flowing water in gravity fields costs less server time.

## Unreleased (2.0.0-dev) — 2026-08-21 (server crash)

- Fixed a server crash near gravity plating after players moved on ships.

## Unreleased (2.0.0-dev) — 2026-08-21 (rails around corners)

- Sticky rails connect around corners, from floor to wall to ceiling.
- Vanilla rails no longer bend toward sticky rails on walls. Replace one rail of a crooked run to straighten it.

## Unreleased (2.0.0-dev) — 2026-08-21 (water around cores)

- Water around a gravity core is drawn as a smooth cube.

## Unreleased (2.0.0-dev) — 2026-08-21 (water around cores)

- Water around a gravity core is drawn as one connected body.

## Unreleased (2.0.0-dev) — 2026-08-21 (water around cores)

- A water cube around a gravity core no longer shows gaps inside.

## Unreleased (2.0.0-dev) — 2026-08-21 (water around cores)

- Streams join water that is pulled another way.
- Water in gravity fields forms new sources as in vanilla.

## Unreleased (2.0.0-dev) — 2026-08-21 (water in plating)

- Water in plating slopes into the stream that leaves it.

## Unreleased (2.0.0-dev) — 2026-08-21 (lava in plating)

- Gravity plating can hold lava. It glows and burns like lava and doesn't mix with water.

## Unreleased (2.0.0-dev) — 2026-08-21 (water leaving a field)

- Water that falls out of a field connects to the plate above it.

## Unreleased (2.0.0-dev) — 2026-08-21 (water at field borders)

- Water connects with a slope where it enters or leaves a field.

## Unreleased (2.0.0-dev) — 2026-08-21 (camera around cores)

- The camera no longer jitters while you circle a ship's gravity core.

## Unreleased (2.0.0-dev) — 2026-08-19 (jumping and flying on ships)

- Jumping and flying in a ship's field keeps you aligned with the ship.
- Snapping to a surface eases in and out.

## Unreleased (2.0.0-dev) — 2026-08-19 (third-person camera)

- The third-person camera turns with the ship.

## Unreleased (2.0.0-dev) — 2026-08-19 (camera on ships)

- Your body and camera no longer lag behind a turning ship.

## Unreleased (2.0.0-dev) — 2026-08-19 (diagnostics)

- More logging for ship riding.

## Unreleased (2.0.0-dev) — 2026-08-19 (fast ships)

- Gravity no longer drops out while you ride a fast-turning ship.

## Unreleased (2.0.0-dev) — 2026-08-19 (diagnostics)

- More logging for gravity fields.

## Unreleased (2.0.0-dev) — 2026-08-19 (standing on ships)

- You stand straight on the deck of a turning ship.
- Walking off plating onto normal ground ends its gravity sooner.

## Unreleased (2.0.0-dev) — 2026-08-19 (reverted experiment)

- An experiment with riding ships, removed again.

## Unreleased (2.0.0-dev) — 2026-08-18 (settings screen)

- The settings screen has sections and presets for Overworld, Moon, Zero-G and Jupiter gravity.
- "Copy to Connected Plates" applies the settings to the whole group at once.

## Unreleased (2.0.0-dev) — 2026-08-17 (items, TNT, minecarts)

- Items, arrows and XP orbs move smoothly in gravity fields.
- TNT and falling blocks follow gravity fields.
- Explosions no longer destroy plating, gravity cores and normalizers.
- Minecarts sit right on sticky rails on walls and roll along them.

## Unreleased (2.0.0-dev) — 2026-08-17 (walking, mobs, rails)

- Walking on plating no longer catches on nothing, and sneaking stops you at edges.
- Mobs on walls no longer jump all the time.
- Sticky rails connect to vanilla rails, form slopes and take minecarts.
- Doors, trapdoors and fence gates placed with the Sticky Caster play their sounds.

## Unreleased (2.0.0-dev) — 2026-08-16 (rename, sticky rails)

- The mod is now called Gravity Unbound, with the id `gravityunbound`. Blocks and items from GravityVS worlds are lost.
- New block Sticky Rail. Minecarts ride it in any orientation.
- Dimensions can have their own gravity. Server option: `dimensionGravity`. API: `DimensionGravity.set` and `clear`.
- Each gravity core has a switch for pulling ships.

## Unreleased (2.0.0-dev) — 2026-08-16 (mobs, projectiles, Sticky Caster)

- Mobs walk on every side of a gravity core and on plated walls without getting stuck.
- Flowing water and lava push you in any gravity.
- New item Sticky Caster: copies a block and places it in any orientation. Sticky chests form double chests.
- Changing a field block's settings needs creative mode.

## Unreleased (2.0.0-dev) — 2026-08-16 (water around cores)

- Water wraps around a gravity-core cube and drains completely when you take the source away.
- Water that flows into a field no longer splashes along its border.

## Unreleased (2.0.0-dev) — 2026-08-16 (flooded fields)

- Water no longer floods a whole gravity field. Replace the field block to drain water that is still stuck.

## Unreleased (2.0.0-dev) — 2026-08-16 (endless water)

- Fields no longer create endless water.

## Unreleased (2.0.0-dev) — 2026-08-16 (water at edges)

- Water flows over the edges of a gravity-core cube.

## Unreleased (2.0.0-dev) — 2026-08-16 (water in plating)

- Flowing water no longer freezes inside plating.

## Unreleased (2.0.0-dev) — 2026-08-16 (water on plated cubes)

- Flowing water passes through gravity plating.
- One water source can cover every side of a plated cube or a gravity core.

## Unreleased (2.0.0-dev) — 2026-08-16 (liquids at edges)

- Liquids flow over every edge of a plated cube.
- Liquids are drawn without gaps where they enter a field.

## Unreleased (2.0.0-dev) — 2026-08-16 (shadows, liquids)

- Shadows follow the way an entity lies.
- Liquids flow around all sides of a gravity core.
- Liquids no longer show see-through gaps at the border of a field.

## Unreleased (2.0.0-dev) — 2026-08-16 (waterlogged plating)

- Gravity plating can be waterlogged.
- Liquids in a field are drawn along its gravity.
- Liquids flow back to normal when a field is removed or changed.

## Unreleased (2.0.0-dev) — 2026-08-16 (liquids in fields)

- Water, lava and other mods' liquids flow along gravity fields. Server option: `gravityAffectsFluids`.

## Unreleased (2.0.0-dev) — 2026-08-16 (sticky chest)

- Sticky chests face the way you look on rotated ships.

## Unreleased (2.0.0-dev) — 2026-08-16 (sticky chest)

- Sticky chests stand on the right side on rotated ships.
- The sticky chest item looks like a chest.
- New API: `GravityBlockHelper.worldDirectionToGrid`, `gravityDownVector`, `placementFacingVector` and a `placementDown` for ships.

## Unreleased (2.0.0-dev) — 2026-08-15 (settings screen, sticky chest)

- New settings screen for plating, gravity cores and normalizers. Right-click one with an empty hand.
- Each field block has its own gravity acceleration. Plating and cores can turn surface snapping off.
- New block Sticky Chest: place it in any direction, on walls and ceilings too.
- Projectiles and freshly spawned mobs follow a field at once.

## Unreleased (2.0.0-dev) — 2026-08-14 (gravity normalizer, falloff)

- New block Gravity Normalizer: sets which way is down in a cube around it. On a ship it turns with the ship.
- Plating and gravity cores have a falloff: full strength everywhere, or weaker with distance.
- Gravity potions work again.
- The config moved to `serverconfig` and is synced to players. New API: `GravityBlockHelper`.

## Unreleased (2.0.0-dev) — 2026-07-18 (edges, corners, mobs)

- Gravity no longer cuts out at the edges of a plated cube.
- Walking from a plated floor onto a plated wall is quick again.
- Mobs no longer slide off moving plated ships.

## Unreleased (2.0.0-dev) — 2026-07-17 (corners, ships, mobs)

- You can walk from a plated floor up the wall and onto the ceiling.
- You keep the right speed when you walk around an edge or slide off something that spins.
- You no longer drift while standing on a moving plated ship.
- Mobs stay on plated cubes and moving plated ships.

## Unreleased (2.0.0-dev) — 2026-07-16 (multiplayer on ships)

- Players on plated ships no longer look frozen to others.
- You no longer slide down slopes in a gravity field while standing still.
- The camera turns smoothly with a ship.

## Unreleased (2.0.0-dev) — 2026-07-16 (edges, multiplayer)

- Players on plated ships no longer float behind the ship for others.
- Walking around the edge of a plated cube no longer gets stuck.
- Plating no longer pulls entities that stand next to it.
- Footsteps are audible around gravity cores.

## Unreleased (2.0.0-dev) — 2026-07-16 (plating on ships)

- Breaking plating on a ship always removes its field.
- Jumping on a moving ship no longer leaves you behind.

## Unreleased (2.0.0-dev) — 2026-07-15 (riding ships)

- Ships carry players who stand on their plating.

## Unreleased (2.0.0-dev) — 2026-07-15 (walls and ships)

- You no longer float above plating on rotated ships.
- You no longer stick to walls or stutter along them.
- You stay on the surface you stand on when a field nearby pulls sideways.

## Unreleased (2.0.0-dev) — 2026-07-15 (changing surfaces)

- Walking from one plated side to another no longer flips back and forth.
- Walking from a plated floor onto a wall no longer throws you into the air.
- You no longer slide down plated walls of a ship.

## Unreleased (2.0.0-dev) — 2026-07-15 (plating)

- Gravity ends when you walk off plating.
- Tilted ships no longer throw you off their walls.
- Breaking plating in creative mode no longer drops the item.

## Unreleased (2.0.0-dev) — 2026-07-15 (ships without plating)

- Ships without a gravity field no longer pull you to their surface.
- You no longer get stuck on the edge between two plates.
- Spectators are not affected by gravity fields.
