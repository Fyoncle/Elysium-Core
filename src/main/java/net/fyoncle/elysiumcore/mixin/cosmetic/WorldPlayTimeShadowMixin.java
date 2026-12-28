package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;

@Mixin(targets = "me.khajiitos.worldplaytime.common.util.PlayTimeRenderer")
public class WorldPlayTimeShadowMixin {

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"), index = 5)
    private static boolean elysiumcore$playTimeShadow(boolean original) {
        return ElysiumCoreClientConfig.config.cosmetic.doWorldListColors || original;
    }
}