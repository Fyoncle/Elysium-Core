package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;

// Draws a vanilla-style block outline around targeted entities.
@Mixin(WorldRenderer.class)
public class EntityOutlineMixin {

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/debug/DebugRenderer;render"))
    private void elysiumcore$outlineEntity(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!ElysiumCoreConfig.config.cosmetic.doEntityOutlines || mc.world == null
                || !(mc.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }
        Entity e = hit.getEntity();
        if (!(e instanceof AbstractDecorationEntity || e instanceof ArmorStandEntity
                || e instanceof EndCrystalEntity)) {
            return;
        }

        float td = mc.getRenderTickCounter().getTickDelta(!mc.world.getTickManager().shouldSkipTick(e));
        Box box = e.getBoundingBox()
                .offset(e.getLerpedPos(td).subtract(e.getPos()))
                .offset(mc.gameRenderer.getCamera().getPos().negate());

        VertexConsumerProvider.Immediate buf = mc.getBufferBuilders().getEntityVertexConsumers();
        WorldRenderer.drawBox(new MatrixStack(), buf.getBuffer(RenderLayer.getLines()), box, 0f, 0f, 0f, 0.4f);
        buf.draw(RenderLayer.getLines());
    }
}