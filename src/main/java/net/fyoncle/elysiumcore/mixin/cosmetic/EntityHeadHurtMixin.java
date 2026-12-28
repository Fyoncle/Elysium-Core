package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.client.HeadHurtState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;

@Mixin(HeadFeatureRenderer.class)
public class EntityHeadHurtMixin {

    @WrapOperation(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/block/entity/SkullBlockEntityRenderer;renderSkull(Lnet/minecraft/util/math/Direction;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/block/entity/SkullBlockEntityModel;Lnet/minecraft/client/render/RenderLayer;)V"))
    private void elysiumcore$renderSkull(Direction direction, float yaw, float animation, MatrixStack matrices,
            VertexConsumerProvider consumers, int light, SkullBlockEntityModel model, RenderLayer layer,
            Operation<Void> original, @Local(argsOnly = true) LivingEntity entity) {
        if (!ElysiumCoreClientConfig.config.cosmetic.doHeadHurtFlash) {
            original.call(direction, yaw, animation, matrices, consumers, light, model, layer);
            return;
        }

        HeadHurtState.renderSkull(LivingEntityRenderer.getOverlay(entity, 0.0f),
                () -> original.call(direction, yaw, animation, matrices, consumers, light, model, layer));
    }
}