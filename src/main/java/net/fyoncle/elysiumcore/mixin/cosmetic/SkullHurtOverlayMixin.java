package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.fyoncle.elysiumcore.client.HeadHurtState;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;

@Mixin(SkullBlockEntityRenderer.class)
public class SkullHurtOverlayMixin {

    @ModifyExpressionValue(method = "renderSkull", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/OverlayTexture;DEFAULT_UV:I"))
    private static int elysiumcore$hurtOverlay(int original) {
        return HeadHurtState.active ? HeadHurtState.overlay : original;
    }
}