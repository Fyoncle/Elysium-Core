package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.fyoncle.elysiumcore.compatibility.ContainerBreakState;

// Fixing https://github.com/alvaro842/AsyncLocator-Refined/issues/13
@Mixin(targets = "brightspark.asynclocator.platform.FabricConfigHelper", remap = false)
public abstract class AsyncLocatorBreakFixMixin {

    @Inject(method = "explorationMapEnabled", at = @At("HEAD"), cancellable = true)
    private void elysiumcore$syncOnBreak(CallbackInfoReturnable<Boolean> cir) {
        if (ElysiumCoreCommonConfig.config.compatibility.asyncLocatorBrokenChestMapFix
                && ContainerBreakState.isDropping()) {
            cir.setReturnValue(false);
        }
    }
}