package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.entity.Entity;

// Fixing https://github.com/Lightning-64/Tide-2/issues/91
@Mixin(targets = "com.li64.tide.registries.entities.misc.fishing.TideFishingHook", remap = false)
public abstract class TideHookCullingFixMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void elysiumcore$neverCull(CallbackInfo ci) {
        if (ElysiumCoreClientConfig.config.compatibility.tideHookCullingFix) {
            ((Entity) (Object) this).ignoreCameraFrustum = true;
        }
    }
}