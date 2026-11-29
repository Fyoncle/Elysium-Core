package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;

@Mixin(LogoDrawer.class)
public class CustomMainMenuLogoMixin {

        @Unique
        private static int elysiumcore$singleplayerY(MinecraftClient client) {
                Screen screen = client.currentScreen;
                if (screen != null) {
                        for (Element child : screen.children()) {
                                if (child instanceof ButtonWidget button
                                                && button.getMessage().getContent() instanceof TranslatableTextContent c
                                                && c.getKey().equals("menu.singleplayer")) {
                                        return button.getY();
                                }
                        }
                }
                return client.getWindow().getScaledHeight() / 4 + 48;
        }

        @WrapOperation(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIFFIIII)V"))
        private void elysiumcore$drawCustomLogo(DrawContext instance, Identifier resourceLocation,
                        int i, int j, float f, float g, int k, int l, int m, int n, Operation<Void> original) {
                if (!(ElysiumCoreConfig.config.cosmetic.doCustomMainMenu
                                && ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo)) {
                        original.call(instance, resourceLocation, i, j, f, g, k, l, m, n);
                        return;
                }

                int buttonTop = elysiumcore$singleplayerY(MinecraftClient.getInstance());
                int above = MainMenu.GAP + MainMenu.LIFT;

                int maxH = buttonTop - above - MainMenu.TOP_MARGIN;
                float scale = Math.max(0.3f, Math.min(1f, maxH / (float) MainMenu.LOGO_H));
                int w = Math.round(MainMenu.LOGO_W * scale);
                int h = Math.round(MainMenu.LOGO_H * scale);

                int centerX = i + 128;
                int x = centerX - w / 2;
                int y = Math.max(buttonTop - above - h, MainMenu.TOP_MARGIN);

                original.call(instance, Textures.MENU_LOGO, x, y, 0f, 0f, w, h, w, h);

                MainMenu.lastLogoY = y;
                MainMenu.lastLogoW = w;
                MainMenu.lastLogoH = h;

                int halfW = Math.min(MainMenu.DIVIDER_MAX_W / 2, centerX - 8);
                int dividerY = y + h + MainMenu.DIVIDER_PAD;
                instance.fill(centerX - halfW, dividerY, centerX + halfW, dividerY + MainMenu.DIVIDER_THICKNESS,
                                MainMenu.DIVIDER_COLOR);
        }

        @WrapOperation(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIFFIIII)V"))
        private void elysiumcore$eraseEditionLogo(DrawContext instance, Identifier resourceLocation,
                        int i, int j, float f, float g, int k, int l, int m, int n, Operation<Void> original) {
                if (!(ElysiumCoreConfig.config.cosmetic.doCustomMainMenu
                                && ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo)) {
                        original.call(instance, resourceLocation, i, j, f, g, k, l, m, n);
                }
        }
}