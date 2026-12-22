package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fyoncle.elysiumcore.compatibility.RecipeViewerState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;

@Mixin(targets = "dev.emi.emi.api.stack.ItemEmiStack", remap = false)
public abstract class EmiItemStackRenderMixin {

    @WrapMethod(method = "render")
    private void elysiumcore$render(DrawContext context, int x, int y, float delta, int flags,
            Operation<Void> original) {
        RecipeViewerState.render(() -> original.call(context, x, y, delta, flags));
    }

    @WrapMethod(method = "renderForBatch")
    private void elysiumcore$renderBatch(VertexConsumerProvider consumers, DrawContext context, int x, int y,
            int z, float delta, Operation<Void> original) {
        RecipeViewerState.render(() -> original.call(consumers, context, x, y, z, delta));
    }
}