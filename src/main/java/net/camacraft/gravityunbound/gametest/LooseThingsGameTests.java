package net.camacraft.gravityunbound.gametest;

import net.camacraft.gravityunbound.api.GravityChangerAPI;
import net.camacraft.gravityunbound.util.RotationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * What lies about loose when its gravity turns: items and experience orbs. The game moves these by rules of their own
 * (no collision while their box touches a block, a push out of it along the world's axes, a pull toward a player).
 */
@GameTestHolder("gravityunbound")
@PrefixGameTestTemplate(false)
public class LooseThingsGameTests {
    private static final Logger LOGGER = LoggerFactory.getLogger("GravityUnbound/test");
    private static final String EMPTY = "empty20";
    /** A turn of their own: what goes astray here can't reach another test. */
    private static final String BATCH = "gravityunbound_loose";
    /** The floor's top and the ceiling's underside in these tests. */
    private static final double FLOOR = 2.0, CEILING = 7.0;

    /** Stone from {@code x0} to {@code x1}, {@code y0} to {@code y1}, over z 2..16. */
    private static void stone(GameTestHelper helper, int x0, int y0, int x1, int y1) {
        for (BlockPos pos : BlockPos.betweenClosed(x0, y0, 2, x1, y1, 16)) {
            helper.setBlock(pos.immutable(), Blocks.STONE.defaultBlockState());
        }
    }

    private static <E extends Entity> E add(GameTestHelper helper, E entity) {
        helper.getLevel().addFreshEntity(entity);
        return entity;
    }

    private static ItemEntity item(GameTestHelper helper, double x, double y, double z) {
        Vec3 at = helper.absoluteVec(new Vec3(x, y, z));
        ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.STONE), 0, 0, 0);
        item.setNeverPickUp();
        return add(helper, item);
    }

    /** Where an entity is, in the test's own coordinates. */
    private static Vec3 at(GameTestHelper helper, Entity entity) {
        return entity.position().subtract(helper.absoluteVec(Vec3.ZERO));
    }

    /**
     * What a body did, tick by tick; in the log only when its test fails. The game moves an item at rest in one tick of
     * four, which one depends on its number: four items in a row meet a turn in each of the four.
     */
    private record Path(ItemEntity item, List<String> steps, double[] lowest, double[] highest, double[] farthest) {
        static Path of(GameTestHelper helper, ItemEntity item) {
            Path path = new Path(item, new ArrayList<>(), new double[] {Double.POSITIVE_INFINITY},
                new double[] {Double.NEGATIVE_INFINITY}, new double[] {Double.NEGATIVE_INFINITY});
            helper.onEachTick(() -> {
                Vec3 at = at(helper, item);
                path.lowest[0] = Math.min(path.lowest[0], at.y);
                path.highest[0] = Math.max(path.highest[0], at.y);
                path.farthest[0] = Math.max(path.farthest[0], at.x);
                path.steps.add("t" + helper.getTick() + " age " + item.tickCount + " at " + at + " going " + item.getDeltaMovement()
                    + (item.onGround() ? " ground" : "") + (item.noPhysics ? " noPhysics" : "") + (item.isRemoved() ? " " + item.getRemovalReason() : "")
                    + " up " + GravityChangerAPI.getUpVector(item).y);
            });
            return path;
        }

        void fail(GameTestHelper helper, String why) {
            LOGGER.info("[GravityUnbound/test] {} of item {}: {}", why, item.getId(), String.join("\n    ", steps));
            helper.fail(why + " (item " + item.getId() + ", at " + at(helper, item) + ")");
        }
    }

    private static List<Path> fourItems(GameTestHelper helper, double x, double y) {
        List<Path> paths = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            paths.add(Path.of(helper, item(helper, x, y, 4.5 + 3.0 * i)));
        }
        return paths;
    }

    /** Items on the floor whose gravity turns upward rise to the ceiling, and lie on the floor again once it is back. */
    @GameTest(template = EMPTY, timeoutTicks = 300, batch = BATCH)
    public static void anItemOnTheFloorFallsToTheCeiling(GameTestHelper helper) {
        stone(helper, 2, 1, 16, 1);
        stone(helper, 2, 7, 16, 7);
        List<Path> paths = fourItems(helper, 9.5, FLOOR);
        double[] up = new double[paths.size()];
        helper.runAfterDelay(40, () -> paths.forEach(path -> GravityChangerAPI.setBaseGravityDirection(path.item, Direction.UP)));
        helper.runAfterDelay(120, () -> {
            for (int i = 0; i < up.length; i++) {
                up[i] = at(helper, paths.get(i).item).y;
                GravityChangerAPI.setBaseGravityDirection(paths.get(i).item, Direction.DOWN);
            }
        });
        helper.runAfterDelay(200, () -> {
            for (int i = 0; i < up.length; i++) {
                Path path = paths.get(i);
                double back = at(helper, path.item).y;
                LOGGER.info("[GravityUnbound/test] item {} with gravity upward: at {} under the ceiling's {}, back at {} on the floor's {} (from {} to {})",
                    i, up[i], CEILING, back, FLOOR, path.lowest[0], path.highest[0]);
                if (path.lowest[0] < FLOOR - 0.05) {
                    path.fail(helper, "the item sank into the floor, down to " + (path.lowest[0] - FLOOR));
                } else if (path.highest[0] > CEILING + 0.05) {
                    path.fail(helper, "the item went into the ceiling by " + (path.highest[0] - CEILING));
                } else if (Math.abs(up[i] - CEILING) > 0.1) {
                    path.fail(helper, "the item isn't on the ceiling: " + (up[i] - CEILING));
                } else if (Math.abs(back - FLOOR) > 0.1) {
                    path.fail(helper, "the item isn't back on the floor: " + (back - FLOOR));
                }
            }
            helper.succeed();
        });
    }

    /** With gravity toward a wall they slide over the floor to the wall and stay there: not into the one, nor through the other. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = BATCH)
    public static void anItemOnTheFloorFallsToTheWall(GameTestHelper helper) {
        stone(helper, 2, 1, 16, 1);
        stone(helper, 16, 2, 16, 6);
        List<Path> paths = fourItems(helper, 8.5, FLOOR);
        helper.runAfterDelay(40, () -> paths.forEach(path -> GravityChangerAPI.setBaseGravityDirection(path.item, Direction.EAST)));
        helper.runAfterDelay(140, () -> {
            for (int i = 0; i < paths.size(); i++) {
                Path path = paths.get(i);
                Vec3 end = at(helper, path.item);
                LOGGER.info("[GravityUnbound/test] item {} with gravity to the east: at {} (lowest {}, farthest {})", i, end, path.lowest[0], path.farthest[0]);
                if (path.lowest[0] < FLOOR - 0.05) {
                    path.fail(helper, "the item sank into the floor, down to " + (path.lowest[0] - FLOOR));
                } else if (path.farthest[0] > 16.05 || Math.abs(end.x - 16.0) > 0.1) {
                    path.fail(helper, "the item isn't at the wall: x " + end.x + ", farthest " + path.farthest[0]);
                } else if (Math.abs(end.z - (4.5 + 3.0 * i)) > 0.5) {
                    path.fail(helper, "the item was thrown aside: z " + end.z);
                }
            }
            helper.succeed();
        });
    }

    /** Items a block is placed over come out of it, whichever way their gravity points. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = BATCH)
    public static void anItemBuriedOnTheCeilingComesOut(GameTestHelper helper) {
        stone(helper, 2, 1, 16, 1);
        stone(helper, 2, 7, 16, 7);
        List<Path> paths = fourItems(helper, 9.5, 6.0);
        paths.forEach(path -> GravityChangerAPI.setBaseGravityDirection(path.item, Direction.UP));
        helper.runAfterDelay(60, () -> {
            for (int i = 0; i < paths.size(); i++) {
                helper.setBlock(new BlockPos(9, 6, 4 + 3 * i), Blocks.STONE.defaultBlockState());
            }
        });
        helper.runAfterDelay(140, () -> {
            for (int i = 0; i < paths.size(); i++) {
                Path path = paths.get(i);
                Vec3 end = at(helper, path.item);
                LOGGER.info("[GravityUnbound/test] item {} buried on the ceiling: at {}", i, end);
                double z = 4.0 + 3.0 * i;
                boolean inside = end.x > 9.0 && end.x < 10.0 && end.z > z && end.z < z + 1.0 && end.y > 6.05;
                if (inside) {
                    path.fail(helper, "the item is still in the block");
                } else if (end.y < 5.9 || end.y > CEILING + 0.05) {
                    path.fail(helper, "the item isn't on the ceiling or under the block");
                }
            }
            helper.succeed();
        });
    }

    /** An orb on the ceiling comes to a player beside it. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = BATCH)
    public static void anOrbOnTheCeilingComesToAPlayer(GameTestHelper helper) {
        stone(helper, 2, 1, 16, 1);
        stone(helper, 2, 7, 16, 7);
        Vec3 from = helper.absoluteVec(new Vec3(7.5, 6.5, 9.5));
        ExperienceOrb orb = add(helper, new ExperienceOrb(helper.getLevel(), from.x, from.y, from.z, 1));
        orb.setDeltaMovement(Vec3.ZERO);
        GravityChangerAPI.setBaseGravityDirection(orb, Direction.UP);
        Player player = helper.makeMockSurvivalPlayer();
        player.setPos(helper.absoluteVec(new Vec3(11.5, 5.2, 9.5)));
        Vec3[] start = {null};
        double[] nearest = {Double.POSITIVE_INFINITY};
        helper.runAfterDelay(40, () -> {
            start[0] = at(helper, orb);
            // (a mock player isn't in the world's list, where the orb looks for one)
            ObfuscationReflectionHelper.setPrivateValue(ExperienceOrb.class, orb, player, "f_20771_");
        });
        helper.onEachTick(() -> {
            if (start[0] != null) nearest[0] = Math.min(nearest[0], Math.abs(orb.getX() - player.getX()));
        });
        helper.runAfterDelay(100, () -> {
            Vec3 east = new Vec3(1, 0, 0);
            LOGGER.info("[GravityUnbound/test] orb on the ceiling: from {} to {}, nearest {} beside the player; east is {} to the orb, {} to a player with its gravity",
                start[0], at(helper, orb), nearest[0], GravityChangerAPI.worldToMovement(orb, east), RotationUtil.vecWorldToPlayer(east, Direction.UP));
            if (Math.abs(start[0].y - CEILING) > 0.1) {
                helper.fail("the orb wasn't on the ceiling: " + start[0]);
            } else if (nearest[0] > 1.0) {
                helper.fail("the orb didn't come to the player: it got no nearer than " + nearest[0]);
            } else {
                helper.succeed();
            }
        });
    }
}
