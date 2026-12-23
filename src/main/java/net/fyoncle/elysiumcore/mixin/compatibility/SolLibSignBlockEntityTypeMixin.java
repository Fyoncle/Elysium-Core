package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bawnorton.mixinsquared.TargetHandler;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;

// Implements https://github.com/Lyof429/SolLib/pull/2
@Mixin(value = BlockEntityType.class, priority = 1500)
public abstract class SolLibSignBlockEntityTypeMixin {

    @TargetHandler(mixin = "net.lcc.sollib.mixin.common.registry.BlockEntityTypeMixin", name = "isValid")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void elysiumcore$restoreSignValidation(
            boolean original, BlockState state,
            CallbackInfoReturnable<Boolean> cir) {
        if (ElysiumCoreCommonConfig.config.compatibility.solLibSignBlockEntityTypeFix) {
            cir.setReturnValue(original);
        }
    }
}
