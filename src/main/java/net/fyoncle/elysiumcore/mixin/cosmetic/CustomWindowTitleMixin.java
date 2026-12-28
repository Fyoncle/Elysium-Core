package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants;
import net.minecraft.client.MinecraftClient;

@Mixin(MinecraftClient.class)
public class CustomWindowTitleMixin {

    @ModifyReturnValue(method = "getWindowTitle", at = @At("RETURN"))
    private String elysiumcore$windowTitle(String original) {
        if (!ElysiumCoreClientConfig.config.cosmetic.doCustomWindowTitle)
            return original;

        int suffix = original.indexOf(" - ");
        return suffix < 0
                ? Constants.Core.ELYSIUM_DAYS_WINDOW_TITLE
                : Constants.Core.ELYSIUM_DAYS_WINDOW_TITLE + original.substring(suffix);
    }
}