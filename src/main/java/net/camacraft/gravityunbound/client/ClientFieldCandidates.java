package net.camacraft.gravityunbound.client;

import net.camacraft.gravityunbound.EntityTags;
import net.camacraft.gravityunbound.util.GCUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * The entities a client's field blocks (plating, cores) can act on, gathered once per client tick for the whole level
 * instead of one entity query per block per tick (2.0.0.12). A client applies fields to the body it moves itself (the
 * local player, what it rides or drives) and to client-predicted non-living bodies (items, carts, TNT); living remotes
 * follow the server's frames. So a plate's candidates are that short list cut down to the ones whose box meets its reach,
 * which is a few box tests, where the per-plate entity query walked the level's entity sections: with hundreds of plates
 * on a ship that query was most of what the plates cost the render thread.
 */
public final class ClientFieldCandidates {
    private static WeakReference<Level> level = new WeakReference<>(null);
    private static long tick = Long.MIN_VALUE;
    private static List<Entity> candidates = List.of();

    private ClientFieldCandidates() {
    }

    /** The level's candidates this tick (render thread). */
    public static List<Entity> candidates(Level world) {
        long now = world.getGameTime();
        if (level.get() == world && tick == now) return candidates;
        ArrayList<Entity> out = new ArrayList<>();
        if (world instanceof ClientLevel client) {
            for (Entity e : client.entitiesForRendering()) {
                if (e.isRemoved() || !EntityTags.canChangeGravity(e)) continue;
                // the plates' own rule for a client: the body this client moves, and client-predicted non-living bodies
                if (!e.isControlledByLocalInstance() && !GCUtil.isClientPlayer(e) && e instanceof LivingEntity) continue;
                out.add(e);
            }
        }
        level = new WeakReference<>(world);
        tick = now;
        candidates = out;
        return out;
    }

    /** The candidates whose box meets {@code box}; the empty list (shared) when none does. */
    public static List<Entity> near(Level world, AABB box) {
        List<Entity> all = candidates(world);
        List<Entity> out = null;
        for (Entity e : all) {
            if (!box.intersects(e.getBoundingBox())) continue;
            if (out == null) out = new ArrayList<>(2);
            out.add(e);
        }
        return out == null ? List.of() : out;
    }
}
