package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

@Mixin(targets = "dev.emi.emi.platform.fabric.EmiAgnosFabric", remap = false)
public abstract class EMIPotionBatchingMixin {

    @Inject(method = "canBatchAgnos", at = @At("HEAD"), cancellable = true)
    private void elysiumcore$allowPotionBatching(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ElysiumCoreClientConfig.config.compatibility.emiPotionBatching
                && (stack.isOf(Items.POTION)
                        || stack.isOf(Items.SPLASH_POTION)
                        || stack.isOf(Items.LINGERING_POTION)
                        || stack.isOf(Items.TIPPED_ARROW)
                        || Registries.ITEM.getId(stack.getItem())
                                .equals(Identifier.of("subterrous", "billowing_potion")))) {
            cir.setReturnValue(true);
        }
    }
}