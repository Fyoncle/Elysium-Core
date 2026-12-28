package net.fyoncle.elysiumcore.mixin.compatibility;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

@Mixin(value = WorldRenderer.class, priority = 1500)
public class AstrocraftSunsetMixin {

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinWorldRenderer", name = "modifySunsetTime")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void elysiumcore$restoreSunsetTime(ClientWorld world, float tickDelta, Operation<Float> original,
            CallbackInfoReturnable<Float> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            cir.setReturnValue(original.call(world, tickDelta));
        }
    }

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinWorldRenderer", name = "modifySunsetAzimuth")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void elysiumcore$restoreSunsetAzimuth(MatrixStack matrices, Quaternionf rotation, CallbackInfo ci) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            matrices.multiply(rotation);
            ci.cancel();
        }
    }

    @TargetHandler(mixin = "mod.lwhrvw.astrocraft.mixin.MixinWorldRenderer", name = "setSunsetBrightness")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void elysiumcore$restoreSunsetBrightness(MatrixStack matrices, Quaternionf rotation, CallbackInfo ci) {
        if (ElysiumCoreClientConfig.config.compatibility.astrocraftSkyColorFix) {
            matrices.multiply(rotation);
            ci.cancel();
        }
    }
}