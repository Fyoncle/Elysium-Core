package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreClient;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;

@Pseudo
@Mixin(targets = "com.faboslav.friendsandfoes.common.client.render.entity.renderer.IceologerEntityRenderer")
public class IceologerRendererMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;getPart(Lnet/minecraft/client/render/entity/model/EntityModelLayer;)Lnet/minecraft/client/model/ModelPart;"))
    private static ModelPart elysiumcore$wrapLayer(EntityRendererFactory.Context ctx, EntityModelLayer layer,
            Operation<ModelPart> original) {
        if (!ElysiumCoreClient.iceologerLayerRegistered
                || !ElysiumCoreClientConfig.config.compatibility.turnFriendsAndFoesIceologerToDrodisIllagers) {
            return original.call(ctx, layer);
        }
        ModelPart root = original.call(ctx, ElysiumCoreClient.ICEOLOGER_REDIRECT);
        if (root.hasChild("arms") && root.getChild("arms").hasChild("left_shoulder")) {
            root.getChild("arms").getChild("left_shoulder").visible = false;
        }
        return root;
    }
}