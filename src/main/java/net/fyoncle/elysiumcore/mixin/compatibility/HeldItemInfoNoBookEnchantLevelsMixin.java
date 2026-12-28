package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Formatting;

// Implementing https://github.com/A5b84/held-item-info/issues/54
@Mixin(targets = "io.github.a5b84.helditeminfo.Appenders", remap = false)
public abstract class HeldItemInfoNoBookEnchantLevelsMixin {

    @ModifyExpressionValue(method = "appendEnchantments*", at = @At(value = "FIELD", target = "Lio/github/a5b84/helditeminfo/TooltipBuilder;stack"), require = 1)
    private static ItemStack elysiumcore$checkBook(ItemStack stack, @Share("hideLevel") LocalBooleanRef hideLevel) {
        hideLevel.set(ElysiumCoreClientConfig.config.compatibility.heldItemInfoHideBookEnchantLevels
                && stack.isOf(Items.ENCHANTED_BOOK));
        return stack;
    }

    @ModifyArg(method = "appendEnchantments*", index = 0, require = 2, at = @At(value = "INVOKE", target = "Lio/github/a5b84/helditeminfo/TooltipBuilder;append(Ljava/util/function/Supplier;)V"))
    private static Supplier<Text> elysiumcore$bookLine(Supplier<Text> original,
            @Local RegistryEntry<Enchantment> enchantment, @Share("hideLevel") LocalBooleanRef hideLevel) {
        if (!hideLevel.get())
            return original;

        return () -> {
            MutableText name = enchantment.value().description().copy();
            Texts.setStyleIfAbsent(name, Style.EMPTY.withColor(
                    enchantment.isIn(EnchantmentTags.CURSE) ? Formatting.RED : Formatting.GRAY));
            return name;
        };
    }
}