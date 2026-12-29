package net.camacraft.gravityunbound.gametest;

import net.camacraft.camafy.compat.gravity.Gravity;
import net.camacraft.gravityunbound.api.GravityChangerAPI;
import net.camacraft.gravityunbound.init.GravityBlocks;
import net.camacraft.gravityunbound.init.GravityMobEffects;
import net.camacraft.gravityunbound.plating.GravityPlatingBlock;
import net.camacraft.gravityunbound.util.DimensionGravity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * A world with a gravity of its own (util.DimensionGravity): what holds where no field does. It is no field itself, so
 * everything about fields goes on as in a world with plain gravity. Each batch has the test world to itself and sets
 * its gravity: half of Earth's in the first, upward in the second.
 */
@GameTestHolder("gravityunbound")
@PrefixGameTestTemplate(false)
public class WorldGravityGameTests {
    private static final Logger LOGGER = LoggerFactory.getLogger("GravityUnbound/test");
    private static final String EMPTY = "empty20";
    private static final String HALF = "gravityunbound_world_half";
    private static final String UPWARD = "gravityunbound_world_up";

    @BeforeBatch(batch = HALF)
    public static void halfGravity(ServerLevel level) {
        DimensionGravity.set(level.dimension().location(), Direction.DOWN, 0.5);
    }

    @AfterBatch(batch = HALF)
    public static void plainAfterHalf(ServerLevel level) {
        DimensionGravity.clear(level.dimension().location());
    }

    @BeforeBatch(batch = UPWARD)
    public static void upwardGravity(ServerLevel level) {
        DimensionGravity.set(level.dimension().location(), Direction.UP, 1.0);
    }

    @AfterBatch(batch = UPWARD)
    public static void plainAfterUpward(ServerLevel level) {
        DimensionGravity.clear(level.dimension().location());
    }

    /** Stone over x, z 2..16 at height {@code y}. */
    private static void slab(GameTestHelper helper, int y) {
        for (int x = 2; x <= 16; x++) {
            for (int z = 2; z <= 16; z++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static Pig pig(GameTestHelper helper, Vec3 at) {
        Pig pig = helper.spawn(EntityType.PIG, at);
        pig.goalSelector.removeAllGoals(goal -> true);
        pig.targetSelector.removeAllGoals(goal -> true);
        pig.setPersistenceRequired();
        return pig;
    }

    private static void plates(GameTestHelper helper, Direction side, BlockPos from, BlockPos to) {
        BlockState plating = GravityBlocks.GRAVITY_PLATING.get().defaultBlockState()
            .setValue(GravityPlatingBlock.directionToProperty(side), true);
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            helper.setBlock(pos.immutable(), plating);
        }
    }

    private static double pull(Pig pig) {
        return pig.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get());
    }

    private static boolean upright(Entity entity) {
        return GravityChangerAPI.getUpVector(entity).y > 0.999;
    }

    /**
     * What has no gravity of its own (a bee or a parrot in the air is flagged like this) stays where it is on a moon,
     * as on Earth. A pig falls with the world's half, and floor plating still pulls a flagged pig down.
     */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = HALF)
    public static void whatFliesKeepsFlying(GameTestHelper helper) {
        slab(helper, 1);
        plates(helper, Direction.DOWN, new BlockPos(4, 2, 4), new BlockPos(7, 2, 7));
        Pig flyer = pig(helper, new Vec3(13.5, 6.0, 13.5));
        flyer.setNoGravity(true);
        double height = flyer.getY();
        Pig plain = pig(helper, new Vec3(13.5, 2.0, 5.5));
        Pig overPlating = pig(helper, new Vec3(6.0, 2.7, 6.0));
        overPlating.setNoGravity(true);

        helper.runAfterDelay(80, () -> {
            double plate = helper.absoluteVec(new Vec3(0, 2.0, 0)).y;
            LOGGER.info("[GravityUnbound/test] half gravity: flyer moved {} (weightless={}), a pig is pulled {} (strength {}), over plating at {} above it",
                flyer.getY() - height, Gravity.isWeightless(flyer), pull(plain), Gravity.strength(plain), overPlating.getY() - plate);
            if (Math.abs(flyer.getY() - height) > 0.05 || !Gravity.isWeightless(flyer)) {
                helper.fail("what has no gravity was pulled by the world's own: it moved " + (flyer.getY() - height));
            } else if (Math.abs(pull(plain) - 0.04) > 1.0E-3 || Math.abs(Gravity.strength(plain) - 0.5) > 1.0E-2) {
                helper.fail("a pig is pulled " + pull(plain) + ", not the world's 0.04 (half of 0.08)");
            } else if (overPlating.getY() - plate > 0.1) {
                helper.fail("plating no longer pulls what has no gravity: " + (overPlating.getY() - plate) + " above it");
            } else {
                helper.succeed();
            }
        });
    }

    /**
     * Beside a plated wall, one block outside the plates' own column, only their sideways bleed reaches, which is no
     * field: a pig there stays upright. In front of the wall it is on the wall.
     */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = HALF)
    public static void besideAPlatedWallNothingPulls(GameTestHelper helper) {
        slab(helper, 1);
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(10, 2, 2), new BlockPos(10, 6, 12))) {
            helper.setBlock(pos.immutable(), Blocks.STONE.defaultBlockState());
        }
        plates(helper, Direction.EAST, new BlockPos(9, 2, 4), new BlockPos(9, 5, 7));
        Pig beside = pig(helper, new Vec3(9.4, 2.0, 8.6));
        Pig before = pig(helper, new Vec3(9.4, 3.0, 6.0));

        helper.runAfterDelay(60, () -> {
            LOGGER.info("[GravityUnbound/test] half gravity, plated wall: beside it down={} up={} at {}, before it down={}",
                GravityChangerAPI.getGravityDirection(beside), GravityChangerAPI.getUpVector(beside),
                helper.relativeVec(beside.position()), GravityChangerAPI.getGravityDirection(before));
            if (GravityChangerAPI.getGravityDirection(before) != Direction.EAST) {
                helper.fail("the wall's plating doesn't pull the pig before it (" + GravityChangerAPI.getGravityDirection(before) + ")");
            } else if (!upright(beside)) {
                helper.fail("the pig beside the plated wall was turned: up is " + GravityChangerAPI.getUpVector(beside));
            } else {
                helper.succeed();
            }
        });
    }

    /** A pig on a plated wall comes down when the plates are gone, and then has the world's gravity. */
    @GameTest(template = EMPTY, timeoutTicks = 300, batch = HALF)
    public static void offTheWallTheWorldPulls(GameTestHelper helper) {
        slab(helper, 1);
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(10, 2, 2), new BlockPos(10, 6, 12))) {
            helper.setBlock(pos.immutable(), Blocks.STONE.defaultBlockState());
        }
        BlockPos from = new BlockPos(9, 2, 4), to = new BlockPos(9, 5, 8);
        plates(helper, Direction.EAST, from, to);
        Pig pig = pig(helper, new Vec3(9.4, 3.5, 6.5));
        Direction[] held = {null};

        helper.runAfterDelay(60, () -> {
            held[0] = GravityChangerAPI.getGravityDirection(pig);
            for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
                helper.setBlock(pos.immutable(), Blocks.AIR.defaultBlockState());
            }
        });
        helper.runAfterDelay(140, () -> {
            double floor = helper.absoluteVec(new Vec3(0, 2.0, 0)).y;
            LOGGER.info("[GravityUnbound/test] half gravity, plates gone: held by {}, then up={} pull={} at {} above the floor",
                held[0], GravityChangerAPI.getUpVector(pig), pull(pig), pig.getY() - floor);
            if (held[0] != Direction.EAST) {
                helper.fail("the pig wasn't on the wall (" + held[0] + ")");
            } else if (!upright(pig) || pig.getY() - floor > 0.1) {
                helper.fail("the pig didn't come down: up is " + GravityChangerAPI.getUpVector(pig) + ", " + (pig.getY() - floor) + " above the floor");
            } else if (Math.abs(pull(pig) - 0.04) > 1.0E-3) {
                helper.fail("the pig is pulled " + pull(pig) + ", not the world's 0.04");
            } else {
                helper.succeed();
            }
        });
    }

    /** A gravity potion turns a pig as it does on Earth, at the strength of the world. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = HALF)
    public static void aPotionTurnsTheWorldsGravity(GameTestHelper helper) {
        slab(helper, 1);
        slab(helper, 6);
        Pig pig = pig(helper, new Vec3(8.5, 2.0, 8.5));
        pig.addEffect(new MobEffectInstance(GravityMobEffects.INVERT.get(), 600, 0));

        helper.runAfterDelay(80, () -> {
            double ceiling = helper.absoluteVec(new Vec3(0, 6.0, 0)).y;
            LOGGER.info("[GravityUnbound/test] half gravity, inverted: down={} pull={} at {} below the ceiling",
                GravityChangerAPI.getGravityDirection(pig), pull(pig), ceiling - pig.getY());
            if (GravityChangerAPI.getGravityDirection(pig) != Direction.UP || ceiling - pig.getY() > 0.1) {
                helper.fail("the inverted pig isn't on the ceiling: down is " + GravityChangerAPI.getGravityDirection(pig)
                    + ", " + (ceiling - pig.getY()) + " below it");
            } else if (Math.abs(pull(pig) - 0.04) > 1.0E-3) {
                helper.fail("the inverted pig is pulled " + pull(pig) + ", not the world's 0.04");
            } else {
                helper.succeed();
            }
        });
    }

    /** In a world whose gravity points up, a pig stands on the ceiling, and what has no gravity stays in the air. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = UPWARD)
    public static void anUpwardWorldTurnsEveryone(GameTestHelper helper) {
        slab(helper, 1);
        slab(helper, 7);
        Pig pig = pig(helper, new Vec3(5.5, 3.0, 5.5));
        Pig flyer = pig(helper, new Vec3(12.5, 4.0, 12.5));
        flyer.setNoGravity(true);
        Vec3 start = flyer.position();

        helper.runAfterDelay(80, () -> {
            double ceiling = helper.absoluteVec(new Vec3(0, 7.0, 0)).y;
            LOGGER.info("[GravityUnbound/test] upward world: down={} up={} at {} below the ceiling, the flyer moved {} in {} ticks, its down {}, its box from {} to {}",
                GravityChangerAPI.getGravityDirection(pig), GravityChangerAPI.getUpVector(pig), ceiling - pig.getY(),
                flyer.position().subtract(start), flyer.tickCount, GravityChangerAPI.getGravityDirection(flyer),
                flyer.getBoundingBox().minY - start.y, flyer.getBoundingBox().maxY - start.y);
            if (GravityChangerAPI.getGravityDirection(pig) != Direction.UP || GravityChangerAPI.getUpVector(pig).y > -0.999) {
                helper.fail("the pig isn't turned: down is " + GravityChangerAPI.getGravityDirection(pig));
            } else if (ceiling - pig.getY() > 0.1 || !pig.onGround()) {
                helper.fail("the pig doesn't stand on the ceiling: " + (ceiling - pig.getY()) + " below it, onGround=" + pig.onGround());
            } else if (Math.abs(flyer.getY() - start.y) > 0.05) {
                helper.fail("what has no gravity was pulled: it moved " + (flyer.getY() - start.y));
            } else {
                helper.succeed();
            }
        });
    }
}
