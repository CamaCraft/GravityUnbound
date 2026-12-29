# How Gravity Unbound works

This is for developers who change the mod or build on it. Blocks that can be placed in any direction are described in [GravityBlockFramework_Design.md](GravityBlockFramework_Design.md).

## Two directions per entity

`GravityCapabilityImpl` keeps the gravity of an entity: a direction, a strength and two frames.

- The physics direction is always one of the six block directions. Vanilla code that needs a grid direction gets this one.
- The visual frame is a rotation that turns smoothly toward the pull. The camera, the model, aiming and movement use it.

`deltaMovement` is stored in the entity's own frame. Down in that vector always means toward the entity's gravity. Convert it with `GravityChangerAPI.movementToWorld` and `worldToMovement`. Don't pick a `RotationUtil` method yourself: players and mobs use two conventions, and they differ when gravity points up.

Projectiles keep their velocity in world space. Fields pull them along the exact direction, which lets them orbit a gravity core.

A rider has the gravity of its vehicle.

## Where gravity comes from

Every tick the capability collects all effects on an entity. The strongest one wins, and effects less than 5 points below it are blended in. Opposite pulls cancel each other out.

| Source | Priority |
|---|---|
| Gravity Anchor in a hand | 1,000,000 |
| Gravity normalizer | 1010 |
| Gravity plating | 1000 minus the distance |
| Gravity core | 990 minus the distance |
| Surface Cling boots | 500 |
| Planet or sun in Genesis's space | 200 |
| `dimensionGravity` and the surface gravity of a Genesis world | 100 |
| Invert effect | 5 |
| Direction effects | the effect's level |

Without any effect the base gravity counts. The Gravity Changer items and `/gravity` change it.

The strength of living entities goes through Forge's `forge:entity_gravity` attribute, so slow falling and other modifiers work with it.

## Client and server

The client works out the gravity of the local player and of the vehicle they drive. It sends the player's frame to the server. The server works out everything else. Clients also apply fields to items, minecarts and other objects they predict.

The server can't replay the collisions of a turned player, so it accepts the position the client sends. `ClientMoveSanity` refuses moves into or through blocks and moves that are too far for one packet.

## Collision

Minecraft can't tilt a hitbox. An entity with a turned frame collides as up to three spheres along its own up instead (`CapsuleCollider`). Projectiles keep their box.

- Obstacles come from the world's blocks, from the blocks of nearby ships and from solid entities such as boats.
- A move runs in small steps. After each step the spheres are pushed out of the deepest contact until nothing overlaps.
- An axis without contact must come back unchanged to the last bit. Vanilla compares these numbers to decide whether an entity stands on the ground.
- The bounding box of such an entity is only a loose box around the spheres. Use `CapsuleCollider.fits` to test for space and `isGroundedInFrame()` to test for ground.
- Spheres would roll down slopes. Pins hold an idle entity in place. They let go on ice, in liquids, while the frame turns and when something pushes hard.

## Ships

- A field block on a ship works in the ship's block grid. Its pull turns with the ship.
- `GravityCoreForceInducer` pulls ships on Valkyrien Skies' physics thread. The ship that carries the field gets the opposite force.
- `ShipBlockShapes` gives plating thin panels that ships collide with.
- Valkyrien Skies 2.4.11 handles its packets on the network thread, which can break the server's entity lists. Camafy moves them to the game threads (its patch `vs_packets_on_game_threads`), so that patch has to be on.
- `build.gradle` pins the core libraries of Valkyrien Skies to the ones inside version 2.4.11. Change them together with the mod.

## Liquids

`FlowingFluidMixin` lets liquids flow along the field at each block, and `GravityLiquidRenderer` draws them turned. `GravityFieldLookup` tells which way is down at a block.

Two rules keep liquids from feeding themselves in a circle:

- Around a gravity core each block has exactly one down. Ties go to down first, then to X, Z and up.
- A liquid never flows into a block from that block's own down side, except around a solid corner.

`tools/fluidsim.py` runs these rules without the game. Try a change there first.

## Adding a field block

1. Implement `GravityFieldLookup.Source` in the block entity.
2. Call `GravityFieldLookup.register` every tick on both sides. An entry expires after 40 ticks. Liquids and particles use it.
3. Find the entities in range every tick and call `applyGravityDirectionEffect` on their capability. For a block on a ship, pass the ship and the direction in the ship's grid.
4. Call `GravityFieldLookup.unregister` when the block is removed.

`GravityNormalizerBlockEntity` is the shortest example.

## Using it from another mod

- `GravityChangerAPI` reads and sets an entity's gravity.
- `DimensionGravity.set` and `clear` change the gravity of a dimension.
- Camafy's `compat.gravity.Gravity` answers most questions without a dependency on this mod.
- A mod that moves an entity itself claims it with Camafy's `PhysicsOwnership`. Fields then leave the entity alone.
- Entity types in the tag `gravityunbound:gravity_immune` ignore all gravity changes.
