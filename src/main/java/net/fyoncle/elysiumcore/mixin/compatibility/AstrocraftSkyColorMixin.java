package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bawnorton.mixinsquared.TargetHandler;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.world.ClientWorld;

@Mixin(value = ClientWorld.class, priority = 1500)
public class AstrocraftSkyColorMixin {
    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinClientWorld", name = "modifySkyBrightness")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void elysiumcore$preserveSkyColor(float original, CallbackInfoReturnable<Float> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            cir.setReturnValue(original);
        }
    }
}