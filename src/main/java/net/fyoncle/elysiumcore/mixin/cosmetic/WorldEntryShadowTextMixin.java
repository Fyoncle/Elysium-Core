package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.gui.screen.world.WorldListWidget;

@Mixin(WorldListWidget.WorldEntry.class)
public class WorldEntryShadowTextMixin {

    @ModifyArg(method = "render", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I"))
    private boolean elysiumcore$shadowString(boolean shadow) {
        return ElysiumCoreClientConfig.config.cosmetic.doWorldListColors || shadow;
    }

    @ModifyArg(method = "render", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"))
    private boolean elysiumcore$shadowText(boolean shadow) {
        return ElysiumCoreClientConfig.config.cosmetic.doWorldListColors || shadow;
    }
}