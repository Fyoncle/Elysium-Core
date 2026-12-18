package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.custommenus.LogoBounds;
import net.fyoncle.elysiumcore.custommenus.MainMenuLayout;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.util.Identifier;

@Mixin(LogoDrawer.class)
public class CustomMainMenuLogoMixin {

        @WrapOperation(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIFFIIII)V"))
        private void elysiumcore$drawCustomLogo(DrawContext context, Identifier texture, int x, int y, float u, float v,
                        int width, int height, int textureWidth, int textureHeight, Operation<Void> original) {
                LogoBounds logo = MainMenuLayout.currentLogo();
                if (logo == null) {
                        original.call(context, texture, x, y, u, v, width, height, textureWidth, textureHeight);
                        return;
                }

                int centerX = x + width / 2;
                original.call(context, Textures.MENU_LOGO, centerX - logo.width() / 2, logo.y(), 0f, 0f,
                                logo.width(), logo.height(), logo.width(), logo.height());

                int half = Math.min(MainMenu.DIVIDER_MAX_W / 2, centerX - 8);
                int dividerY = logo.y() + logo.height() + MainMenu.DIVIDER_PAD;
                context.fill(centerX - half, dividerY, centerX + half, dividerY + MainMenu.DIVIDER_THICKNESS,
                                MainMenu.DIVIDER_COLOR);
        }

        @WrapOperation(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIFFIIII)V"))
        private void elysiumcore$editionLogo(DrawContext context, Identifier texture, int x, int y, float u, float v,
                        int width, int height, int textureWidth, int textureHeight, Operation<Void> original) {
                if (MainMenuLayout.currentLogo() == null)
                        original.call(context, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        }
}