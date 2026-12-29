package net.camacraft.gravityunbound.util;

import net.camacraft.gravityunbound.EntityTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.api.ships.properties.ShipTransform;
import org.valkyrienskies.mod.common.util.EntityDraggingInformation;
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a body a ship carries stands in the ship's own space, on the server.
 *
 * <p>Valkyrien Skies 2.4.11 moves a server ship to its new pose at the end of the server tick ({@code postTickGame}) and
 * the bodies it carries right after it, by the same step. So while the levels tick, a mob, an item or a parked car
 * stands on the ship's current pose. A player's world position comes from its own client's packets instead and belongs
 * to a pose of the ship up to two and a half ticks older, more over a slow connection. Read against the current one it
 * is that much of the ship's motion off its place on the deck: the speed over 20 in world blocks for each tick, and 16
 * times that in a 1/16 ship's own blocks (the ships VS Genesis's space makes). Past the plating's margin the server lost
 * the field of a player its client still held, let the held surface go, and its capsule watchdog sent the plain world's
 * gravity every two seconds ("capsule mode stuck with no gravity influence"): on a 1/16 ship from about 10 m/s, at full
 * size from about 80.
 *
 * <p>So a player is read at the ship-relative place its client reported (VS keeps it,
 * {@code serverRelativePlayerPosition}) while that report still matches where the player is, else against the ship's
 * pose of the last tick; every other body against the current pose. (Read against the last one, a parked car lost its
 * plating from about 110 m/s on: a tick's motion off the plates.) The slower the connection, the farther behind the
 * place in the world: the plates ask for the ship's riders instead of looking only around themselves
 * ({@link #withRiders}). The client has no such lag (its ships
 * move and its bodies are carried at the end of the client tick, together), and a ship at rest needs nothing: both
 * answer the current pose. {@code -Dgravityunbound.carriedPose=false} reads players against the current pose too.
 */
public final class ShipCarriedPose {
    /** Off: players are read against the ship's current pose too, as before 2.0.0.13. */
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("gravityunbound.carriedPose"));
    /** A ship whose pose moved less than this since the last tick (world blocks) counts as at rest. */
    private static final double AT_REST = 1.0e-3;
    /**
     * How many ticks of the ship's motion a rider's place in the world may be behind its place on the deck: two and a
     * half at home, and what the connection takes there and back on top (this leaves close to 400 ms).
     */
    private static final double MOST_TICKS_BEHIND = 10.0;
    /** How far from a field's box a rider's feet may be to be looked at (a player's height and a little). */
    private static final double REACH = 2.5;

    private ShipCarriedPose() {
    }

    /**
     * World to ship space for {@code entity}'s position (its feet, and with the same matrix its eyes) on {@code ship}:
     * on the server, for a player the ship carries, the matrix that puts it where it stands on the deck (see the class).
     */
    public static Matrix4dc worldToShipFor(Entity entity, Ship ship) {
        ShipTransform now = ship.getTransform();
        if (!ENABLED || entity.level().isClientSide() || !(entity instanceof Player)
                || !(entity instanceof IEntityDraggingInformationProvider provider)) {
            return now.getWorldToShip();
        }
        EntityDraggingInformation info = provider.getDraggingInformation();
        Long stoodOn = info == null ? null : info.getLastShipStoodOn();
        if (stoodOn == null || stoodOn != ship.getId()) {
            return now.getWorldToShip();
        }
        ShipTransform prev = ship.getPrevTickTransform();
        if (prev == null || prev == now) {
            return now.getWorldToShip();
        }
        Vector3dc reported = info.getServerRelativePlayerPosition();
        if (reported != null) {
            Vector3d atPrev = prev.getShipToWorld().transformPosition(reported, new Vector3d());
            Vector3d atNow = now.getShipToWorld().transformPosition(reported, new Vector3d());
            double step = atPrev.distance(atNow);
            if (step < AT_REST) {
                return now.getWorldToShip();
            }
            // the report is the client's own word for as long as it rides this ship; only a player that was just
            // teleported away is farther from it than its connection is slow
            double x = entity.getX(), y = entity.getY(), z = entity.getZ();
            double off = Math.min(atPrev.distance(x, y, z), atNow.distance(x, y, z));
            if (off <= MOST_TICKS_BEHIND * step + scale(now)) {
                Vector3d at = now.getWorldToShip().transformPosition(x, y, z, new Vector3d());
                return new Matrix4d().translation(reported.x() - at.x, reported.y() - at.y, reported.z() - at.z)
                        .mul(now.getWorldToShip());
            }
        }
        return prev.getWorldToShip();
    }

    /**
     * A ship-space box in the world, wide enough for the bodies the ship carries: the box at the ship's current pose,
     * and on the server, when the ship moved since the last tick, also where it was then and a tick's motion before
     * that. {@code atCurrent} is the box at the current pose, already worked out.
     */
    public static AABB worldBoxWithCarried(Ship ship, AABB shipBox, AABB atCurrent, boolean server) {
        if (!ENABLED || !server) {
            return atCurrent;
        }
        ShipTransform now = ship.getTransform();
        ShipTransform prev = ship.getPrevTickTransform();
        if (prev == null || prev == now) {
            return atCurrent;
        }
        Vector3dc p = prev.getPositionInWorld(), n = now.getPositionInWorld();
        if (p.distanceSquared(n) < AT_REST * AT_REST
                && now.getShipToWorldRotation().equals(prev.getShipToWorldRotation(), 1.0e-6)) {
            return atCurrent;
        }
        AABB atPrev = net.camacraft.camafy.compat.vs.impl.VsTyped.transformBox(prev.getShipToWorld(), shipBox);
        return atCurrent.minmax(atPrev.expandTowards(p.x() - n.x(), p.y() - n.y(), p.z() - n.z()));
    }

    /**
     * {@code found} and the players {@code ship} carries that are missing in it though they stand in or beside
     * {@code shipBox} (in the ship's own space): on a fast ship the place the server has for a player can be many
     * blocks behind the plates that hold it. Server only.
     */
    public static List<Entity> withRiders(Level level, Ship ship, AABB shipBox, List<Entity> found) {
        if (!ENABLED || level.isClientSide()) {
            return found;
        }
        ShipTransform now = ship.getTransform();
        ShipTransform prev = ship.getPrevTickTransform();
        if (prev == null || prev == now) {
            return found;
        }
        // how far the field itself moved: the rim of a ship that only turns is fast too
        Vector3d middle = new Vector3d(0.5 * (shipBox.minX + shipBox.maxX), 0.5 * (shipBox.minY + shipBox.maxY), 0.5 * (shipBox.minZ + shipBox.maxZ));
        Vector3d atPrev = prev.getShipToWorld().transformPosition(middle, new Vector3d());
        if (atPrev.distance(now.getShipToWorld().transformPosition(middle, new Vector3d())) < 0.05 * scale(now)) {
            return found;
        }
        List<Entity> all = found;
        AABB near = shipBox.inflate(REACH);
        for (Player player : level.players()) {
            if (!(player instanceof IEntityDraggingInformationProvider provider)) {
                continue;
            }
            EntityDraggingInformation info = provider.getDraggingInformation();
            Long stoodOn = info == null ? null : info.getLastShipStoodOn();
            if (stoodOn == null || stoodOn != ship.getId()) {
                continue;
            }
            Vector3dc reported = info.getServerRelativePlayerPosition();
            if (reported == null || !near.contains(reported.x(), reported.y(), reported.z())
                    || found.contains(player) || !EntityTags.canChangeGravity(player)) {
                continue;
            }
            if (all == found) {
                all = new ArrayList<>(found);
            }
            all.add(player);
        }
        return all;
    }

    private static double scale(ShipTransform t) {
        Vector3dc s = t.getShipToWorldScaling();
        double v = Math.abs(s.x());
        return Double.isFinite(v) && v > 1.0e-6 ? v : 1.0;
    }
}
