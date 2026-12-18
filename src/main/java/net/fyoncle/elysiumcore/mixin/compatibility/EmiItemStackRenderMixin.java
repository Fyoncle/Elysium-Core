package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.RecipeViewerState;

@Mixin(targets = "dev.emi.emi.api.stack.ItemEmiStack", remap = false)
public abstract class EmiItemStackRenderMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$recipeViewerBegin(CallbackInfo ci) {
        RecipeViewerState.active = true;
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void elysiumcore$recipeViewerEnd(CallbackInfo ci) {
        RecipeViewerState.active = false;
    }
}