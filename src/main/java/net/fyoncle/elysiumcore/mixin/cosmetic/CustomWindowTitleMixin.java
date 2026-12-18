package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants;
import net.minecraft.client.MinecraftClient;

@Mixin(MinecraftClient.class)
public class CustomWindowTitleMixin {

    @ModifyReturnValue(method = "getWindowTitle", at = @At("RETURN"))
    private String elysiumcore$windowTitle(String original) {
        return ElysiumCoreConfig.config.cosmetic.doCustomWindowTitle
                ? Constants.Core.ELYSIUM_DAYS_WINDOW_TITLE
                : original;
    }
}