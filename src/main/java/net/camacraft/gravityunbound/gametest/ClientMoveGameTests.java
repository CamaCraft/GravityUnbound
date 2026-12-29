package net.camacraft.gravityunbound.gametest;

import net.camacraft.gravityunbound.util.MostLately;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** What the server allows a move for that it takes on a client's word. */
@GameTestHolder("gravityunbound")
@PrefixGameTestTemplate(false)
public class ClientMoveGameTests {
    /** A ship that jerks back and forth: once its hardest jolt is long past, the ones after it still count. */
    @GameTest(template = "empty20")
    public static void everyJoltOfAShipIsRemembered(GameTestHelper helper) {
        MostLately ship = new MostLately();
        long start = 1000L;
        same(helper, ship.with(start, 1.2, 18), 1.2, "the first jolt");
        for (int tick = 1; tick <= 18; tick++) same(helper, ship.with(start + tick, 0.8, 18), 1.2, tick + " ticks after the first jolt");
        for (int tick = 19; tick <= 36; tick++) same(helper, ship.with(start + tick, 0.0, 18), 0.8, tick + " ticks after the first jolt, at rest");
        same(helper, ship.with(start + 37, 0.0, 18), 0.0, "at rest for longer than it looks back");
        same(helper, ship.with(start + 37, 0.5, 18), 0.5, "a second move in the same tick");
        same(helper, ship.with(start + 37, 0.1, 18), 0.5, "a third, slower move in the same tick");
        same(helper, ship.with(start - 500, 0.0, 18), 0.0, "after the clock went back");
        helper.succeed();
    }

    private static void same(GameTestHelper helper, double was, double expected, String when) {
        helper.assertTrue(was == expected, when + ": " + was + " instead of " + expected);
    }
}
