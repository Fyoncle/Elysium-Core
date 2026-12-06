package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantment;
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

    @Inject(method = "lambda$appendEnchantments$2", at = @At("HEAD"), cancellable = true)
    private static void elysiumcore$orderedLine(
            RegistryEntry<Enchantment> enchantment, int level, CallbackInfoReturnable<Text> cir) {
        elysiumcore$hideLevel(enchantment, cir);
    }

    @Inject(method = "lambda$appendEnchantments$3", at = @At("HEAD"), cancellable = true)
    private static void elysiumcore$remainingLine(
            Object2IntMap.Entry<RegistryEntry<Enchantment>> mapEntry,
            RegistryEntry<Enchantment> enchantment, CallbackInfoReturnable<Text> cir) {
        elysiumcore$hideLevel(enchantment, cir);
    }

    private static void elysiumcore$hideLevel(RegistryEntry<Enchantment> enchantment,
            CallbackInfoReturnable<Text> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ElysiumCoreConfig.config.compatibility.heldItemInfoHideBookEnchantLevels
                || client.player == null
                || !client.player.getMainHandStack().isOf(Items.ENCHANTED_BOOK)) {
            return;
        }
        MutableText name = enchantment.value().description().copy();
        Texts.setStyleIfAbsent(name, Style.EMPTY.withColor(
                enchantment.isIn(EnchantmentTags.CURSE) ? Formatting.RED : Formatting.GRAY));
        cir.setReturnValue(name);
    }
}