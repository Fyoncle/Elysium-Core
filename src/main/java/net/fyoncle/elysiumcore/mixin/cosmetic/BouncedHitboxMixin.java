package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;

// Bounced hardcodes its click zone as: y = 30 + primaryPos(), width = 310, height = 44.
// Point it at the real logo instead. Only applied when Bounced is loaded (see plugin).
@Mixin(targets = "band.kessokuteatime.bounced.Bounced", remap = false)
public class BouncedHitboxMixin {

    @Unique
    private static boolean elysiumcore$customLogoActive() {
        return ElysiumCoreConfig.config.cosmetic.doCustomMainMenu
                && ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo;
    }

    @WrapOperation(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, at = @At(value = "INVOKE", remap = false, target = "Lband/kessokuteatime/bounced/Bounced;primaryPos()D"))
    private static double elysiumcore$hitboxY(Operation<Double> original) {
        double base = original.call();
        return elysiumcore$customLogoActive() ? base + (MainMenu.lastLogoY - MainMenu.VANILLA_LOGO_Y) : base;
    }

    @ModifyConstant(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, constant = @Constant(doubleValue = 310.0))
    private static double elysiumcore$hitboxWidth(double original) {
        return elysiumcore$customLogoActive() ? MainMenu.lastLogoW : original;
    }

    @ModifyConstant(method = { "lambda$onInitializeClient$0", "lambda$onInitializeClient$1",
            "lambda$onInitializeClient$2" }, remap = false, require = 0, constant = @Constant(doubleValue = 44.0))
    private static double elysiumcore$hitboxHeight(double original) {
        return elysiumcore$customLogoActive() ? MainMenu.lastLogoH : original;
    }
}