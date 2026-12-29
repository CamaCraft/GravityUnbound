package net.camacraft.gravityunbound.mixin;

import net.camacraft.gravityunbound.api.GravityChangerAPI;
import net.camacraft.gravityunbound.util.CapsuleCollider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Mixin(ExperienceOrb.class)
public class ExperienceOrbMixin {
    @ModifyArg(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
        ),
        index = 1
    )
    private double multiplyGravity(double x) {
        // Camafy's real local gravity: Ad Astra leaves XP orbs at Earth's (see FallingBlockMixin)
        return x * net.camacraft.camafy.compat.gravity.Gravity.strength(((Entity) (Object) this));
    }

    // Vanilla ExperienceOrb.tick adds the world-space offset-to-player straight onto the orb's
    // LOCAL deltaMovement: getDeltaMovement().add(vec3.normalize().scale(...)).
    // This is the only Vec3.add(Vec3) call in tick(); convert the attraction vector into the
    // directions the orb's velocity is read in before it is added (a player's would mirror it under upward gravity).
    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;add(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 wrapOperation_tick_addAttraction(Vec3 deltaMovement, Vec3 attraction, Operation<Vec3> original) {
        return original.call(deltaMovement, GravityChangerAPI.worldToMovement((Entity) (Object) this, attraction));
    }

    /** As for an item ({@link ItemEntityMixin}): the game pushes an orb about while its box touches a block. */
    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/phys/AABB;)Z"
        )
    )
    private boolean wrapOperation_tick_noCollision(Level level, AABB box, Operation<Boolean> original) {
        return original.call(level, box) || CapsuleCollider.keepsOut((Entity) (Object) this);
    }
}
