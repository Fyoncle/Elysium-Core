package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import me.pajic.rearm.ReArm;
import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;

@Pseudo
@Mixin(targets = "archives.tater.penchant.util.PenchantmentHelper", remap = false)
public abstract class PenchantReArmMixin {

    @ModifyReturnValue(method = "canEnchantItem", at = @At("RETURN"))
    private static boolean elysiumcore$applyReArmEnchantments(
            boolean original, ItemStack stack, RegistryEntry<Enchantment> enchantment) {

        if (!ElysiumCoreCommonConfig.config.compatibility.penchantReArmEnchantments)
            return original;

        var config = ReArm.CONFIG;

        if (stack.isIn(ItemTags.AXES)) {
            if (enchantment.matchesKey(Enchantments.LOOTING))
                return original || config.axe.acceptLooting.get();

            if (enchantment.matchesKey(Enchantments.KNOCKBACK))
                return original || config.axe.acceptKnockback.get();

            if (enchantment.matchesKey(Enchantments.LOYALTY))
                return original || config.axe.requireLoyaltyForRecall.get();
        }

        if (stack.isIn(ItemTags.SWORDS)) {
            if (enchantment.matchesKey(Enchantments.KNOCKBACK)
                    && config.sword.rejectKnockback.get())
                return false;
        }

        if (stack.isIn(ItemTags.BOW_ENCHANTABLE)) {
            if (enchantment.matchesKey(Enchantments.MULTISHOT))
                return original || config.bow.acceptMultishot.get();
        }

        if (stack.isIn(ItemTags.CROSSBOW_ENCHANTABLE)) {
            if (enchantment.matchesKey(Enchantments.POWER))
                return original || config.crossbow.acceptPower.get();

            if (enchantment.matchesKey(Enchantments.INFINITY))
                return original || config.crossbow.acceptInfinity.get();

            if (enchantment.matchesKey(Enchantments.MULTISHOT)
                    && config.crossbow.rejectMultishot.get())
                return false;
        }

        return original;
    }
}