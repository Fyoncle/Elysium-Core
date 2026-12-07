package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fyoncle.elysiumcore.compatibility.EnchantmentInsightsTooltipState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

// Implementing https://github.com/Fuzss/enchantment-insights/issues/34
@Mixin(targets = "fuzs.enchantmentinsights.client.gui.component.EnchantmentComponents", remap = false)
public abstract class EnchantmentInsightsBookTrackerMixin {

    @WrapMethod(method = "getAllEnchantments")
    private static Stream<?> elysiumcore$trackBook(ItemStack itemStack, Operation<Stream<?>> original) {
        EnchantmentInsightsTooltipState.holdingBook = itemStack.isOf(Items.ENCHANTED_BOOK);
        return original.call(itemStack);
    }
}