
package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.HoneyBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

@Mixin(HoneyBottleItem.class)
public abstract class UndrinkableDimensionalTearsMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void elysiumcore$preventDrinking(
            World world,
            PlayerEntity user,
            Hand hand,
            CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        if (!ElysiumCoreCommonConfig.config.compatibility.undrinkableDimensionalTears)
            return;

        ItemStack stack = user.getStackInHand(hand);

        if (stack.getItem().getClass().getName().equals(
                "com.ordana.dimensional_tears.items.DimensionalTearsBottleItem")) {

            cir.setReturnValue(TypedActionResult.pass(stack));
        }
    }
}
