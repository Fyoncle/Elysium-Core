package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

@Mixin(targets = {
        "io.github.a5b84.helditeminfo.config.HeldItemInfoConfig",
        "io.github.a5b84.helditeminfo.config.HeldItemInfoConfig$HeldItemInfoAutoConfig"
}, remap = false)
public abstract class HeldItemInfoMountedOffsetMixin {

    @ModifyReturnValue(method = "verticalOffset", at = @At("RETURN"))
    private int elysiumcore$raiseWhenMounted(int original) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.getVehicle() instanceof LivingEntity) {
            return original + ElysiumCoreClientConfig.config.compatibility.heldItemInfoMountedVerticalOffset;
        }
        return original;
    }
}