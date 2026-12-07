package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.entity.LivingEntity;

// Fixing https://github.com/legoraft/simple-armor-hud/issues/78
@Mixin(targets = "com.armorhud.armor.TrinketsArmorAccessor", remap = false)
public abstract class SimpleArmorHudHideTrinketsMixin {

    @WrapOperation(method = "initialize", at = @At(value = "INVOKE", target = "Ldev/emi/trinkets/api/TrinketsApi;getTrinketComponent"))
    private Optional<?> elysiumcore$hideTrinkets(LivingEntity entity, Operation<Optional<?>> original) {
        if (!ElysiumCoreConfig.config.compatibility.simpleArmorHudHideTrinkets) {
            return original.call(entity);
        }
        return Optional.empty();
    }
}