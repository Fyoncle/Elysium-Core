package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

@Mixin(value = TitleScreen.class, priority = 2000)
public class CustomMainMenuMixin extends Screen {

    protected CustomMainMenuMixin(Text title) {
        super(title);
    }

    @WrapOperation(method = "render", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V"))
    private void elysiumcore$shiftSplash(SplashTextRenderer instance, DrawContext context, int screenWidth,
            TextRenderer textRenderer, int alpha, Operation<Void> original) {
        int shift = 0;
        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenu
                && ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo) {
            ButtonWidget singleplayer = this.elysiumcore$find("menu.singleplayer");
            if (singleplayer != null)
                shift = Math.max(0, singleplayer.getY() - MainMenu.LOGO_BLOCK - MainMenu.VANILLA_LOGO_Y);
        }
        context.getMatrices().push();
        context.getMatrices().translate(0f, shift, 0f);
        original.call(instance, context, screenWidth, textRenderer, alpha);
        context.getMatrices().pop();
    }

    @Unique
    private ButtonWidget elysiumcore$find(String translationKey) {
        for (Element child : this.children()) {
            if (child instanceof ButtonWidget button
                    && button.getMessage().getContent() instanceof TranslatableTextContent content
                    && content.getKey().equals(translationKey)) {
                return button;
            }
        }
        return null;
    }
}