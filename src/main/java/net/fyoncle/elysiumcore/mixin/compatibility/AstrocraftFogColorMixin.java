package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.world.ClientWorld;

@Mixin(value = BackgroundRenderer.class, priority = 1500)
public class AstrocraftFogColorMixin {

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinBackgroundRenderer", name = "modifyFogSkyAngle")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void elysiumcore$restoreFogSkyAngle(ClientWorld world, float tickDelta, Operation<Float> original,
            CallbackInfoReturnable<Float> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            cir.setReturnValue(original.call(world, tickDelta));
        }
    }

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinBackgroundRenderer", name = "modifyFogColor")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void elysiumcore$restoreFogColor(float original, CallbackInfoReturnable<Float> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            cir.setReturnValue(original);
        }
    }

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinBackgroundRenderer", name = "modifySunsetFog")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void elysiumcore$restoreSunsetFog(float original, CallbackInfoReturnable<Float> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            cir.setReturnValue(original);
        }
    }
}