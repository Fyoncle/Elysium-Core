package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;

@Mixin(InventoryScreen.class)
public abstract class RecipeBookPositionMixin extends AbstractInventoryScreen<PlayerScreenHandler> {

    @Unique
    private static final int ELYSIUMCORE$BUTTON_X = 104;

    protected RecipeBookPositionMixin(PlayerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$moveRecipeButton(CallbackInfo ci) {
        ElysiumCoreConfig.Cosmetic cfg = ElysiumCoreConfig.config.cosmetic;

        if (cfg.recipeButtonX == 0 && cfg.recipeButtonY == 0)
            return;

        for (Element child : this.children()) {
            if (child instanceof TexturedButtonWidget button
                    && button.getWidth() == 20
                    && button.getHeight() == 18) {
                button.setPosition(
                        this.x + ELYSIUMCORE$BUTTON_X + cfg.recipeButtonX,
                        this.height / 2 - 22 + cfg.recipeButtonY);
                break;
            }
        }
    }
}