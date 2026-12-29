package net.camacraft.gravityunbound.util;

import java.util.Arrays;

/** The highest of the values noted in the last ticks: every tick counts, not only the one that was the highest so far. */
public final class MostLately {
    /** The longest time (ticks) it can look back. */
    public static final int LONGEST = 63;

    private final double[] values = new double[LONGEST + 1];
    private final long[] ticks = new long[LONGEST + 1];
    private long last = Long.MIN_VALUE;

    public MostLately() {
        Arrays.fill(ticks, Long.MIN_VALUE);
    }

    /** Notes {@code value} for the tick {@code time} and answers the highest of the last {@code memory} ticks and this one. */
    public double with(long time, double value, int memory) {
        int slot = (int) (time & LONGEST);
        values[slot] = ticks[slot] == time ? Math.max(values[slot], value) : value;
        ticks[slot] = time;
        last = time;
        long from = time - Math.min(memory, LONGEST);
        double most = value;
        for (int i = 0; i <= LONGEST; i++) {
            if (ticks[i] >= from && ticks[i] <= time && values[i] > most) most = values[i];
        }
        return most;
    }

    /** Whether nothing was noted from {@code time} on, or the clock went back. */
    public boolean idleSince(long time) {
        return last < time || last > time + LONGEST;
    }
}
