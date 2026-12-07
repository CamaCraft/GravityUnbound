package net.camacraft.gravityunbound.mixin;

import net.camacraft.gravityunbound.api.GravityChangerAPI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * The entity-reading constructor (ServerEntity's hurtMarked push, the
 * sprint-knockback sent to a hit player) packs the entity's LOCAL
 * deltaMovement; the client's lerpMotion converts an incoming packet from
 * WORLD space into its own frame, so under a rotated frame the push arrived
 * rotated twice. The packed motion is rebuilt from the world-space velocity
 * after vanilla's constructor ran, packed by the (id, motion) constructor so
 * that its clamp and scale, and any other mod's packing, apply: CoFH Core
 * writes the motion as half-floats at that constructor's tail and its client
 * reads them back as half-floats, so vanilla's 1/8000 written over them came
 * out as NaN or hundreds of blocks a tick for a player on a turned frame
 * (every hurt or knockback on wall or ceiling plating flung them).
 */
@Mixin(ClientboundSetEntityMotionPacket.class)
public abstract class ClientboundSetEntityMotionPacketMixin {

    @Shadow
    @Final
    @Mutable
    private int xa;

    @Shadow
    @Final
    @Mutable
    private int ya;

    @Shadow
    @Final
    @Mutable
    private int za;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void gravityunbound$worldMotion(Entity entity, CallbackInfo ci) {
        if (GravityChangerAPI.isAimDefault(entity)) {
            return;
        }
        Vec3 world = GravityChangerAPI.movementToWorld(entity, entity.getDeltaMovement());
        ClientboundSetEntityMotionPacket packed = new ClientboundSetEntityMotionPacket(entity.getId(), world);
        this.xa = packed.getXa();
        this.ya = packed.getYa();
        this.za = packed.getZa();
    }
}
