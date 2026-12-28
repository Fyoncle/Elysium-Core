package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.entry.RegistryEntry;

// Implementing https://github.com/lukasabbe/bookshelf-inspector/issues/39
@Mixin(targets = "com.lukasabbe.renderer.HudRenderer", remap = false)
public abstract class BookshelfInspectorNoEnchantLevelsMixin {

    @WrapOperation(method = "hudRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/component/type/ItemEnchantmentsComponent;getLevel(Lnet/minecraft/registry/entry/RegistryEntry;)I", remap = true), require = 0)
    private static int elysiumcore$hideEnchantLevel(
            ItemEnchantmentsComponent instance,
            RegistryEntry<Enchantment> enchantment,
            Operation<Integer> original) {
        if (!ElysiumCoreClientConfig.config.compatibility.bookshelfInspectorHideEnchantLevels)
            return original.call(instance, enchantment);
        return 1;
    }
}