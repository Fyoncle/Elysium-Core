package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.fyoncle.elysiumcore.ElysiumCore;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.render.entity.model.EntityModelLayer;

@Pseudo
@Mixin(targets = "com.faboslav.friendsandfoes.common.client.render.entity.renderer.IceologerEntityRenderer")
public class IceologerRendererMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;getPart(Lnet/minecraft/client/render/entity/model/EntityModelLayer;)Lnet/minecraft/client/model/ModelPart;"), index = 0)
    private static EntityModelLayer elysium$redirectLayer(EntityModelLayer original) {
        return ElysiumCoreConfig.config.compatibility.turnFriendsAndFoesIceologerToDrodisIllagers
                ? ElysiumCore.ICEOLOGER_REDIRECT
                : original;
    }
}