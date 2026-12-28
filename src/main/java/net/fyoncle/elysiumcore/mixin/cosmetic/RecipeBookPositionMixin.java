package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;

@Mixin(InventoryScreen.class)
public abstract class RecipeBookPositionMixin {

    @WrapOperation(method = "init", at = @At(value = "NEW", target = "(IIIILnet/minecraft/client/gui/screen/ButtonTextures;Lnet/minecraft/client/gui/widget/ButtonWidget$PressAction;)Lnet/minecraft/client/gui/widget/TexturedButtonWidget;"))
    private TexturedButtonWidget elysiumcore$recipeButton(int x, int y, int width, int height, ButtonTextures textures,
            ButtonWidget.PressAction action, Operation<TexturedButtonWidget> original) {
        if (textures != RecipeBookWidget.BUTTON_TEXTURES)
            return original.call(x, y, width, height, textures, action);

        ButtonWidget.PressAction toggle = button -> {
            action.onPress(button);
            elysiumcore$offsetButton(button);
        };
        TexturedButtonWidget button = original.call(x, y, width, height, textures, toggle);
        elysiumcore$offsetButton(button);
        return button;
    }

    @Unique
    private static void elysiumcore$offsetButton(ButtonWidget button) {
        ElysiumCoreClientConfig.Cosmetic cfg = ElysiumCoreClientConfig.config.cosmetic;
        if (cfg.recipeButtonX != 0 || cfg.recipeButtonY != 0)
            button.setPosition(button.getX() + cfg.recipeButtonX, button.getY() + cfg.recipeButtonY);
    }
}