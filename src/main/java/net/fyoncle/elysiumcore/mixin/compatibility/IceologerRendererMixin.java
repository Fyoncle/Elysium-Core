package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.fyoncle.elysiumcore.ElysiumCoreClient;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;

@Pseudo
@Mixin(targets = "com.faboslav.friendsandfoes.common.client.render.entity.renderer.IceologerEntityRenderer")
public class IceologerRendererMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;getPart(Lnet/minecraft/client/render/entity/model/EntityModelLayer;)Lnet/minecraft/client/model/ModelPart;"))
    private static ModelPart elysium$redirectLayer(EntityRendererFactory.Context ctx, EntityModelLayer original) {
        if (!ElysiumCoreConfig.config.compatibility.turnFriendsAndFoesIceologerToDrodisIllagers) {
            return ctx.getPart(original);
        }
        ModelPart root = ctx.getPart(ElysiumCoreClient.ICEOLOGER_REDIRECT);
        if (root.hasChild("arms") && root.getChild("arms").hasChild("left_shoulder")) {
            root.getChild("arms").getChild("left_shoulder").visible = false;
        }
        return root;
    }
}