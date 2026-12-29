# Blocks in any direction

Vanilla blocks can't hang upside down or lie on their side. The sticky blocks of Gravity Unbound can. They stay on the block grid and take any of its 24 orientations. How gravity itself works is described in [GravitySystem_Overview.md](GravitySystem_Overview.md).

An orientation has two parts: the side the bottom of the block points to (`BOTTOM`) and a quarter turn around its own up axis (`SPIN`). Camafy's `Rotation24` turns directions, shapes and models by it.

| Block | What works in any direction |
|---|---|
| Sticky Chest | Storage, lid animation and double chests |
| Sticky Rail | Straight, curved and sloped rails, links around corners and minecarts |
| Sticky Mimic | Look, collision and sounds of the copied block. Doors, trapdoors and fence gates open. |

The Sticky Caster places the Sticky Mimic. It copies any block without a block entity. The copy has no logic: no redstone, no growth and no connections to its neighbors.

There are no powered, activator or detector rails, and minecarts don't ride sticky rails on Valkyrien Skies ships.

## Placing a turned block

`GravityBlockHelper` has the directions that placement code needs:

- `placementDown(entity, level, pos)`: the grid direction that is down for the player. On a ship it is a direction in the ship's grid.
- `placementHorizontalFacing(entity)`: use it instead of `getHorizontalDirection()`.
- `gravityDownVector(entity)` and `placementFacingVector(entity)`: the same as exact vectors in the world.
- `worldDirectionToGrid` and `worldPositionToGrid`: from the world into the grid of the block. On a ship that is the ship's grid.
- `localToWorld` and `worldToLocal`: between the player's directions and the world's.

Turn vectors into the grid first and snap them to a direction last. The other way around picks the wrong side on a tilted ship.

Valkyrien Skies already turns the player into the ship's grid while a block is placed there. Don't convert the look or the position again in `getStateForPlacement`. `Rotation24Placement.fromPlacement` shows how to do it.

`StickyChestBlock` is the full example, with block state, turned shapes, renderer and menu.
