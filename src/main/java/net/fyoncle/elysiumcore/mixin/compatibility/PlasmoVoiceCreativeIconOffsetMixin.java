package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;

@Mixin(targets = "su.plo.voice.client.render.voice.HudIconRenderer", remap = false)
public abstract class PlasmoVoiceCreativeIconOffsetMixin {

    @ModifyConstant(method = "renderIcon", constant = @Constant(intValue = -10))
    private int elysiumcore$creativeIconOffset(int original) {
        return ElysiumCoreConfig.config.compatibility.plasmoVoiceCreativeIconOffset;
    }
}