# Gravity Unbound

Every entity gets its own gravity: a direction and a strength instead of the world's one "down". Walk on walls and ceilings, around a small cube planet or across the underside of a moving Valkyrien Skies ship, with collision, the camera, water, projectiles and the rest following your gravity so that someone standing upside down can't tell. API-first: its blocks and items are reference implementations as much as content. Forge 1.20.1, both sides.

Gravity Unbound was GravityVS before 2.0 (mod id `gravityunbound`); it started from qouteall's GravityChanger and min2222's Forge port (credits below). GPL-3.0.

## Install

The jar into `mods` on the server and every client, with [Camafy](https://github.com/Camawama/Camafy) 0.1.89 or later (below 0.2) and Valkyrien Skies 2.4.11 or later, both mandatory. Optional, used when present: Ad Astra (planet gravity and its fluids), VS Genesis (celestial gravity, through Camafy), VMod (ship schematics with fields), Vanilla Backport, Alex's Caves, Pehkui. MixinExtras and MixinSquared are bundled. Config: `<world>/serverconfig/gravity-apivs.toml` (the file keeps its old name).

## Features

### Where gravity comes from
An entity's gravity is resolved each tick from, lowest priority first: the **base gravity** (world-down unless an item, effect or `/gravity` changed it); the **dimension's** (`dimensionGravity`: `"minecraft:the_nether=up,0.5"`); **gravity fields** from the three field blocks (overlapping fields blend; normalizer beats plating beats core, nearer beats farther); **direct effects** (potions, tipped arrows, a held Gravity Anchor). Strength goes through Forge's entity-gravity attribute, so slow falling and other modifiers compose with it.

### Field blocks
Each has a settings screen (right-click with an empty hand, creative only): field size, acceleration (Overworld, Moon, Zero-G and Jupiter presets), falloff, a preview; the screen lays itself out in two columns or scrolls where the window is small.
- **Gravity Plating** and **Dense Gravity Plating**: on any face of a block, pulling onto that face (or pushing away) in a column `platingMaxLevel` blocks deep; per-face settings, "Copy to Connected Plates", waterloggable.
- **Gravity Core**: a spherical field toward its centre; players walk round whatever surrounds it, projectiles can orbit it (`gravityCoreDefaultRange`, `gravityCoreMaxRange`).
- **Gravity Normalizer**: a cubic safe room with one fixed down; on a ship it covers the ship and turns with it (`normalizerDefaultRange`, `normalizerMaxRange`).

### Items, effects and enchantments
**Gravity Changers** (six directions, and AOE versions), **Gravity Anchors** (hold one to keep a direction), the **Sticky Caster**; the **Surface Cling** boots enchantment (cling to any block surface, walls, ceilings and ships, moving or not); the **Sticky Chest**, **Sticky Rail** and **Sticky Mimic**, placed in any of the 24 orientations; the effects Gravity Increase and Decrease, Up, Down, North, South, East and West Gravity, Invert and Reverse.

### What follows your gravity
Players and mobs (collision, planet-walking, the camera, swimming), projectiles, items, XP, TNT and falling blocks, water and lava (`gravityAffectsFluids`), particles (`gravityAffectsParticles`), explosions, knockback, elytra, name tags and shadows. With gravity at plain world-down everything behaves exactly as vanilla; idle entities take a fast path (`idleEntityFastPaths`).

### Valkyrien Skies
Plating, cores and normalizers work on ships and turn with them; ships can be pulled by cores and plating (`gravityCoreAffectsShips`, `gravityPlatingAffectsShips`, `gravityCoreShipForceMultiplier`); a ship's plating carries its riders' weight (`shipFieldsCarryWeight`); players walk anywhere on a moving ship with Surface Cling; ships collide with plating panels (`shipsCollideWithPlatingPanels`). The server reads a body on a moving ship's plating at its place on the deck, so the plating holds a player at any speed the ship flies (`-Dgravityunbound.carriedPose=false` switches that off for a run).

### Celestial gravity (VS Genesis)
In Genesis' space each body pulls what is near it toward its centre, inverse-square from its surface out to its reach, and turns it to stand on the body (`celestialGravity`, `celestialGravityAffectsShips`); a world that is a Genesis body has that body's surface gravity (`celestialSurfaceGravity`); a ship leaving a planet gets a grace before the planet pulls it back (`celestialDepartureGraceSeconds`, `celestialDepartureRampSeconds`, `celestialDepartureClearFactor`). Strength and reach per body come from Camafy (`/planet gravity`); the "Genesis x Ad Astra" add-on's weightless space is read as such. `/gravity celestial ...` inspects it.

### Server checks
A player moving with turned gravity is moved by the position their client reports, because vanilla's check doesn't know a turned body. The server checks those moves itself: into or through a block (the world's or a ship's, with a tolerance for the ship's motion), or more than 20 blocks in one packet, is refused and logged. `-Dgravityunbound.clientMoveSanity=false`, `-Dgravityunbound.clientMoveShips=false`, `-Dgravityunbound.clientMoveSpeed=false` switch the parts off for a run.

## Commands

`/gravity` needs operator level 2, or `gravityunbound.command.gravity` from a permissions mod (LuckPerms, through Camafy's `Permissions`): `set_base_direction <direction> [entities]`, `set_relative_base_direction`, `randomize_base_direction`, `set_base_strength <strength> [entities]`, `reset [entities]`, `view`, `celestial ...`.

## Configuration

`<world>/serverconfig/gravity-apivs.toml`: `gravityStrengthMultiplier`, `rotationTime` (ms of a gravity flip's turn), `worldVelocity`, `resetGravityOnRespawn`, `adjustPositionAfterChangingGravity`, `autoJumpOnGravityPlateInnerCorner`, `voidDamageAboveWorld`, `voidDamageOnHorizontalFallTooFar`; the field keys above and `artificialGravityDimensions` (zero-g worlds where fields also accelerate what they hold: Ad Astra's orbits, Genesis' space and wormhole), `artificialGravityAcceleration`, `dimensionGravity`; the ship keys above and `shipFieldDamping`, `shipFieldsAffectWorldFluids`, `shipFluidWakeBudget`, `vmodSchematicsSkipFieldContacts`; the `Celestial Gravity` keys; `Performance`: `idleEntityFastPaths`. Every key is explained beside its value.

## API

`net.camacraft.gravityunbound.api` (`GravityAPI`) reads and sets an entity's gravity direction and strength. Gravity Unbound registers itself as Camafy's gravity provider, so other mods ask Camafy's `compat.gravity.Gravity` without depending on this mod; a mod that scripts an entity claims it through Camafy's `PhysicsOwnership` and the fields leave it alone. Two local velocity conventions differ under UP gravity (`vecEntityToWorld` keeps x, `vecPlayerToWorld` negates it): a mod adding a local velocity uses the convention `Entity.move` reads it in. More in `docs/`: `GravitySystem_Overview.md`, `CapsuleCollider_Explained.md`, `GravityBlockFramework_Design.md`, `UpstreamIssueReports.md`, and the history in `docs/CHANGELOG.md`.

## Building

Java 17, Forge 1.20.1: `./gradlew build` after Camafy's `./gradlew publishToMavenLocal`; the jar that bundles MixinExtras and MixinSquared is the `-all` one in `build/libs`. `./gradlew runGameTestServer` runs the gametests.

## Credits and licence

Original mod: https://github.com/qouteall/GravityChanger/tree/1.20.4; original Forge fork: https://github.com/min2222/Gravity-API. GPL-3.0.
