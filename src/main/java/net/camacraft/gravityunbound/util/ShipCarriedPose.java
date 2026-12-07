package net.camacraft.gravityunbound.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.api.ships.properties.ShipTransform;
import org.valkyrienskies.mod.common.util.EntityDraggingInformation;
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider;

/**
 * Where a body a ship carries stands in the ship's own space, on the server (2.0.0.13).
 *
 * <p>Valkyrien Skies 2.4.11 moves a server ship to its new pose at the start of the server tick and moves the bodies it
 * carries at other times: the dragger after every level has ticked, and a player wherever its own ship-motion packet
 * puts it (the ship-relative place its client sent, turned into the world with the pose the ship has when the packet is
 * handled: between two ticks, or in the middle of one when the server waits for a chunk and runs its queued work). So
 * while the plates and the capability look at it, a carried body's world position belongs to the ship's pose of the
 * last tick, of this one, or (measured in the harness) half a tick before the last. Read against the current pose it is
 * up to one and a half ticks of the ship's motion off its place on the deck: the speed over 20 in world blocks, and 16
 * times that in a 1/16 ship's own blocks (the ships VS Genesis's space makes). Past the plating's margin the server lost
 * the field of a player its client still held, let the held surface go, and its capsule watchdog sent the plain world's
 * gravity every two seconds ("capsule mode stuck with no gravity influence"): on a 1/16 ship from about 10 m/s, at full
 * size from about 80.
 *
 * <p>So a player is read at the ship-relative place its client reported (VS keeps it,
 * {@code serverRelativePlayerPosition}) while that report still matches where the player is, and another carried body
 * against the ship's pose of the last tick, the pose the dragger placed it with. The client has no such lag (its ships
 * move and its bodies are carried at the end of the client tick, together), and a ship at rest needs nothing: both
 * answer the current pose. {@code -Dgravityunbound.carriedPose=false} reads every body against the current pose again,
 * as before 2.0.0.13.
 */
public final class ShipCarriedPose {
    /** Off: every body is read against the ship's current pose, as before 2.0.0.13. */
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("gravityunbound.carriedPose"));
    /** A ship whose pose moved less than this since the last tick (world blocks) counts as at rest. */
    private static final double AT_REST = 1.0e-3;

    private ShipCarriedPose() {
    }

    /**
     * World to ship space for {@code entity}'s position (its feet, and with the same matrix its eyes) on {@code ship}:
     * on the server, for a body the ship carries, the matrix that puts it where it stands on the deck (see the class).
     */
    public static Matrix4dc worldToShipFor(Entity entity, Ship ship) {
        ShipTransform now = ship.getTransform();
        if (!ENABLED || entity.level().isClientSide() || !(entity instanceof IEntityDraggingInformationProvider provider)) {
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
        if (entity instanceof Player) {
            Vector3dc reported = info.getServerRelativePlayerPosition();
            if (reported != null) {
                Vector3d atPrev = prev.getShipToWorld().transformPosition(reported, new Vector3d());
                Vector3d atNow = now.getShipToWorld().transformPosition(reported, new Vector3d());
                double step = atPrev.distance(atNow);
                if (step < AT_REST) {
                    return now.getWorldToShip();
                }
                // the report is the player's own while it lies where the ship has carried it lately (within a tick and
                // a half of the ship's motion, or a quarter of a ship block); a player who left the ship is soon farther
                double x = entity.getX(), y = entity.getY(), z = entity.getZ();
                double off = Math.min(atPrev.distance(x, y, z), atNow.distance(x, y, z));
                if (off <= 1.5 * step + 0.25 * scale(now)) {
                    Vector3d at = now.getWorldToShip().transformPosition(x, y, z, new Vector3d());
                    return new Matrix4d().translation(reported.x() - at.x, reported.y() - at.y, reported.z() - at.z)
                            .mul(now.getWorldToShip());
                }
            }
            return prev.getWorldToShip();
        }
        return info.isEntityBeingDraggedByAShip() ? prev.getWorldToShip() : now.getWorldToShip();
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

    private static double scale(ShipTransform t) {
        Vector3dc s = t.getShipToWorldScaling();
        double v = Math.abs(s.x());
        return Double.isFinite(v) && v > 1.0e-6 ? v : 1.0;
    }
}
