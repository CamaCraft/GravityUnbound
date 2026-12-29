package net.camacraft.gravityunbound.mixin;

import net.camacraft.gravityunbound.api.GravityChangerAPI;
import net.camacraft.gravityunbound.util.CapsuleCollider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {
    public ItemEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }
    
    @ModifyConstant(method = "Lnet/minecraft/world/entity/item/ItemEntity;tick()V", constant = @Constant(doubleValue = -0.04))
    private double multiplyGravity(double constant) {
        return constant * GravityChangerAPI.getGravityStrength(this);
    }

    /**
     * The game switches an item's collision off, and pushes it out, as soon as its box touches a block. A turned item's box is a
     * loose hull that reaches into the block it lies on, so the item sank through the floor. Its capsule keeps it out by itself.
     */
    @WrapOperation(
        method = "Lnet/minecraft/world/entity/item/ItemEntity;tick()V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"
        )
    )
    private boolean wrapOperation_tick_noCollision(Level level, Entity self, AABB box, Operation<Boolean> original) {
        return original.call(level, self, box) || CapsuleCollider.keepsOut(self);
    }
}
