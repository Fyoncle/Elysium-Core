package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.compatibility.EnchantmentInsightsTooltipState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;

// Implementing https://github.com/Fuzss/enchantment-insights/issues/34
@Mixin(targets = "fuzs.enchantmentinsights.client.handler.EnchantedItemTooltipHandler", remap = false)
public abstract class EnchantmentInsightsNoBookEnchantLevelsMixin {

    @Inject(method = "addLevelComponent", at = @At("HEAD"), cancellable = true)
    private static void elysiumcore$skipBookLevel(
            RegistryEntry<Enchantment> enchantment, int level, MutableText name, CallbackInfo ci) {
        if (ElysiumCoreClientConfig.config.compatibility.enchantmentInsightsHideBookEnchantLevels
                && EnchantmentInsightsTooltipState.holdingBook) {
            ci.cancel();
        }
    }
}