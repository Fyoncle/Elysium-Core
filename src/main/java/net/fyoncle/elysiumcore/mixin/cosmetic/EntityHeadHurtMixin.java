package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.client.HeadHurtState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

@Mixin(HeadFeatureRenderer.class)
public class EntityHeadHurtMixin {

    private static final String RENDER = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void elysiumcore$headHurtStart(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
            LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress,
            float headYaw, float headPitch, CallbackInfo ci) {
        if (ElysiumCoreConfig.config.cosmetic.doHeadHurtFlash) {
            HeadHurtState.overlay = LivingEntityRenderer.getOverlay(entity, 0.0f);
            HeadHurtState.active = true;
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void elysiumcore$headHurtEnd(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
            LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress,
            float headYaw, float headPitch, CallbackInfo ci) {
        HeadHurtState.active = false;
    }
}