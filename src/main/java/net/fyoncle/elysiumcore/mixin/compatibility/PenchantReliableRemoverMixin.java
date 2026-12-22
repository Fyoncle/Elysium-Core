package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.evandev.reliable_remover.api.ReliableRemoverAPI;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

@Mixin(targets = "archives.tater.penchant.menu.PenchantmentMenu", remap = false)
public abstract class PenchantReliableRemoverMixin {

    @ModifyExpressionValue(method = { "onContentChanged",
            "method_7609" }, at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;", ordinal = 0))
    private Stream<RegistryEntry<Enchantment>> elysiumcore$filterBlockedEnchantments(
            Stream<RegistryEntry<Enchantment>> enchantments, @Local ItemStack stack) {
        if (!ElysiumCoreCommonConfig.config.compatibility.penchantHideBlockedEnchantments)
            return enchantments;

        return enchantments.filter(enchantment -> !ReliableRemoverAPI.isEnchantmentBlocked(stack, enchantment));
    }
}