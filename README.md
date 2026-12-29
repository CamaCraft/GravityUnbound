# Gravity Unbound

Gravity Unbound gives every entity its own gravity, with any direction and strength. Walk on walls and ceilings, around a small planet or on the underside of a flying Valkyrien Skies ship.

The mod was called GravityVS before 2.0.

## Features

- Gravity Plating pulls everything in front of it onto one side of a block, or pushes it away.
- A Gravity Core pulls from all sides, so you can walk around a small planet. Projectiles can orbit it.
- A Gravity Normalizer gives a cube of space one fixed down. On a ship it turns with the ship.
- The camera, mobs, items, projectiles, minecarts, particles, water and lava all follow the gravity they are in.
- Fields work on moving ships and also pull other ships.
- The Surface Cling enchantment for boots lets you walk up any wall and across any ceiling.
- A Gravity Changer sets your gravity. A Gravity Anchor changes it while you hold it.
- Potions and tipped arrows change the direction or the strength for a while.
- Sticky Chests and Sticky Rails go on walls and ceilings. The Sticky Caster copies a block and places the copy in any direction.
- With VS Genesis, the sun, planets and moons pull you and your ship in space.

Right-click a field block with an empty hand in creative mode to change its size, strength and falloff and what it affects.

The mod has no crafting or brewing recipes. Take its items from the creative menu, or add recipes with a data pack.

## Installation

Gravity Unbound needs:

- Forge 47.4 or later
- [Camafy](https://github.com/CamaCraft/Camafy) 0.1.89 or later
- Valkyrien Skies 2.4.11 or later

Put all jars in the `mods` folder of the server and of every client, in the same versions.

## Commands

All commands need operator level 2 or the permission `gravityunbound.command.gravity`. Without `[entities]` they change you.

| Command | What it does |
|---|---|
| `/gravity set_base_direction <direction> [entities]` | Sets which way is down outside of fields |
| `/gravity set_relative_base_direction <direction> [entities]` | Does the same with directions as you see them, such as `forward` or `left` |
| `/gravity randomize_base_direction [entities]` | Picks a random direction |
| `/gravity set_base_strength <strength> [entities]` | Sets the strength, from -20 to 20. Normal is 1. |
| `/gravity reset [entities]` | Brings back normal gravity |
| `/gravity view` | Shows your gravity outside of fields |
| `/gravity celestial` | Shows which bodies of VS Genesis pull you |

## Configuration

The settings are in `<world>/serverconfig/gravity-apivs.toml`. The server sends them to its players. Every option is explained in the file. These are the ones people ask for:

| Option | Default | What it does |
|---|---|---|
| `dimensionGravity` | empty | Gravity of a dimension, for example `"minecraft:the_nether=up,0.5"` |
| `gravityStrengthMultiplier` | 1.0 | Makes all gravity stronger or weaker |
| `platingMaxLevel` | 64 | Longest reach of Gravity Plating in blocks |
| `gravityCoreMaxRange`, `normalizerMaxRange` | 32 | Largest size of a Gravity Core's and a Normalizer's field |
| `gravityAffectsFluids` | true | Liquids flow along fields |
| `gravityCoreAffectsShips`, `gravityPlatingAffectsShips` | true | Fields pull ships |
| `celestialGravity` | true | Bodies of VS Genesis pull in space |
| `resetGravityOnRespawn` | true | Players respawn with normal gravity |

## For developers

You need Java 17. Run `./gradlew publishToMavenLocal` in Camafy first, then `./gradlew build` here. Use the jar in `build/libs` that ends in `-all`. `./gradlew runGameTestServer` runs the game tests.

`GravityChangerAPI` reads and sets an entity's gravity. [How Gravity Unbound works](docs/GravitySystem_Overview.md) explains the code and how to add a field block. [Blocks in any direction](docs/GravityBlockFramework_Design.md) covers the sticky blocks. All changes are in the [changelog](docs/CHANGELOG.md).

## License and credits

GPL-3.0, see [LICENSE](LICENSE).

- Original mod: https://github.com/qouteall/GravityChanger/tree/1.20.4
- Original Forge fork: https://github.com/min2222/Gravity-API

The original mod is by Gaider10, forked by qouteall. The Forge fork is by min01.
