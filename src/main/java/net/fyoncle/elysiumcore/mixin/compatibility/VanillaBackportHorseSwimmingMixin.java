package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

@Mixin(value = LivingEntity.class, priority = 900)
public abstract class VanillaBackportHorseSwimmingMixin {

    @Unique
    private static final TagKey<EntityType<?>> ELYSIUMCORE$FLOATING_MOUNTS = TagKey.of(RegistryKeys.ENTITY_TYPE,
            Identifier.ofVanilla("can_float_while_ridden"));

    @Dynamic("Added by Vanilla Backport")
    @Inject(method = "postTravelInFluid()V", at = @At("TAIL"), remap = false)
    private void elysiumcore$floatWithoutRider(CallbackInfo ci) {
        if (!ElysiumCoreCommonConfig.config.compatibility.vanillaBackportHorseSwimming)
            return;

        LivingEntity entity = (LivingEntity) (Object) this;

        if (!entity.hasPassengers()
                && entity.isTouchingWater()
                && entity.getType().isIn(ELYSIUMCORE$FLOATING_MOUNTS)
                && entity.getFluidHeight(FluidTags.WATER) > entity.getSwimHeight()) {
            entity.setVelocity(entity.getVelocity().add(0.0, 0.04F, 0.0));
        }
    }

    @WrapOperation(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;shouldDismountUnderwater()Z"))
    private boolean elysiumcore$preventUnderwaterDismount(
            Entity vehicle, Operation<Boolean> original) {
        if (ElysiumCoreCommonConfig.config.compatibility.vanillaBackportHorseSwimming
                && vehicle.getType().isIn(ELYSIUMCORE$FLOATING_MOUNTS)) {
            return false;
        }

        return original.call(vehicle);
    }

    @WrapOperation(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;swimUpward(Lnet/minecraft/registry/tag/TagKey;)V"))
    private void elysiumcore$preventDoubleBuoyancy(
            LivingEntity entity, TagKey<Fluid> fluid, Operation<Void> original) {
        if (ElysiumCoreCommonConfig.config.compatibility.vanillaBackportHorseSwimming
                && fluid.equals(FluidTags.WATER)
                && !entity.hasPassengers()
                && entity.getType().isIn(ELYSIUMCORE$FLOATING_MOUNTS)
                && entity.getFluidHeight(FluidTags.WATER) > entity.getSwimHeight()) {
            return;
        }

        original.call(entity, fluid);
    }
}