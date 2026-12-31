package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.Identifier;
import shcm.shsupercm.fabric.citresewn.cit.CITContext;

@Mixin(targets = "shcm.shsupercm.fabric.citresewn.defaults.cit.conditions.ConditionComponents", remap = false)
public abstract class CITResewnPotionConditionMixin {
    @Shadow
    private ComponentType<?> componentType;
    @Shadow
    private String componentMetadata;
    @Shadow
    private String matchValue;

    @Unique
    private Identifier elysiumcore$exactPotionId;

    @Inject(method = "load", at = @At("RETURN"))
    private void elysiumcore$preparePotionCondition(CallbackInfo ci) {
        elysiumcore$exactPotionId = null;
        if (componentType == DataComponentTypes.POTION_CONTENTS
                && "potion".equals(componentMetadata)
                && matchValue.indexOf(':') > 0
                && !matchValue.startsWith("regex:")
                && !matchValue.startsWith("iregex:")
                && !matchValue.startsWith("pattern:")
                && !matchValue.startsWith("ipattern:")) {
            elysiumcore$exactPotionId = Identifier.tryParse(matchValue);
        }
    }

    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void elysiumcore$fastPotionCondition(CITContext context,
            CallbackInfoReturnable<Boolean> cir) {
        if (elysiumcore$exactPotionId == null
                || !ElysiumCoreClientConfig.config.compatibility.citResewnPotionOptimization)
            return;

        PotionContentsComponent contents = context.stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) {
            cir.setReturnValue(false);
            return;
        }

        var key = contents.potion().get().getKey();
        if (key.isPresent()) {
            cir.setReturnValue(elysiumcore$exactPotionId.equals(key.get().getValue()));
        }
    }
}