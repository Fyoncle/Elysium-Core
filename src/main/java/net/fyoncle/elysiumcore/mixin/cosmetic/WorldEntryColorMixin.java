package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.util.Formatting;

@Mixin(WorldListWidget.WorldEntry.class)
public class WorldEntryColorMixin {

    @ModifyConstant(method = "render", constant = @Constant(intValue = 0xFFFFFF))
    private int elysiumcore$titleColor(int original) {
        return ElysiumCoreConfig.config.cosmetic.doWorldListColors ? Formatting.WHITE.getColorValue() : original;
    }

    @ModifyArg(method = "render", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I"))
    private boolean elysiumcore$shadowString(boolean shadow) {
        return ElysiumCoreConfig.config.cosmetic.doWorldListColors || shadow;
    }

    @ModifyArg(method = "render", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"))
    private boolean elysiumcore$shadowText(boolean shadow) {
        return ElysiumCoreConfig.config.cosmetic.doWorldListColors || shadow;
    }
}