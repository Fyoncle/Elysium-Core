package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.BlockAttachedEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityOutlineMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void elysiumcore$outlineEntity(Entity entity, double x, double y, double z,
            float yaw, float tickDelta, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {

        if (!ElysiumCoreClientConfig.config.cosmetic.doEntityOutlines) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null
                || client.options.hudHidden
                || !(client.crosshairTarget instanceof EntityHitResult hit)
                || hit.getEntity() != entity) {
            return;
        }

        if (!(entity instanceof BlockAttachedEntity
                || entity instanceof ArmorStandEntity
                || entity instanceof EndCrystalEntity)
                || entity.isInvisibleTo(client.player)) {
            return;
        }

        Box box = entity.getBoundingBox()
                .offset(x - entity.getX(), y - entity.getY(), z - entity.getZ())
                .expand(0.002D);

        WorldRenderer.drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getLines()),
                box, 0.0F, 0.0F, 0.0F, 0.4F);
    }
}