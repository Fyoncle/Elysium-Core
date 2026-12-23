package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.item.Item;

@Pseudo
@Mixin(targets = "com.ianm1647.farmersknives.fabric.FKPlatformImpl", remap = false)
public abstract class FarmersKnivesItemSettingsMixin {

    @ModifyExpressionValue(method = "createKnifeItem", at = @At(value = "NEW", target = "net/minecraft/item/Item$Settings", remap = true))
    private static Item.Settings elysiumcore$preserveSettings(
            Item.Settings original,
            @Local(argsOnly = true) Item.Settings settings) {
        if (!ElysiumCoreCommonConfig.config.compatibility.farmersKnivesItemSettingsFix)
            return original;
        return settings;
    }
}