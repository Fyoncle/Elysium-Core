package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCore;

@Mixin(targets = "band.kessokuteatime.bounced.Bounced", remap = false)
public class BouncedHitboxMixin {

    @WrapOperation(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, at = @At(value = "INVOKE", remap = false, target = "Lband/kessokuteatime/bounced/Bounced;primaryPos()D"))
    private static double elysiumcore$hitboxY(Operation<Double> original) {
        return original.call() + (ElysiumCore.logoY - 30);
    }

    @ModifyConstant(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, constant = @Constant(doubleValue = 310.0))
    private static double elysiumcore$hitboxWidth(double original) {
        return ElysiumCore.logoW;
    }

    @ModifyConstant(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, constant = @Constant(doubleValue = 44.0))
    private static double elysiumcore$hitboxHeight(double original) {
        return ElysiumCore.logoH;
    }
}