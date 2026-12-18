package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.custommenus.LogoBounds;
import net.fyoncle.elysiumcore.custommenus.MainMenuLayout;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;

@Mixin(value = TitleScreen.class, priority = 2000)
public abstract class CustomMainMenuMixin implements MainMenuLayout.LogoHost {

    @Unique
    private LogoBounds elysiumcore$logo;

    @Override
    public void elysiumcore$setLogo(LogoBounds bounds) {
        this.elysiumcore$logo = bounds;
    }

    @Override
    public LogoBounds elysiumcore$getLogo() {
        return this.elysiumcore$logo;
    }

    @WrapOperation(method = "render", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V"))
    private void elysiumcore$shiftSplash(SplashTextRenderer instance, DrawContext context, int screenWidth,
            TextRenderer textRenderer, int alpha, Operation<Void> original) {
        int shift = elysiumcore$logo == null ? 0 : Math.max(0, elysiumcore$logo.y() - MainMenu.VANILLA_LOGO_Y);
        if (shift == 0) {
            original.call(instance, context, screenWidth, textRenderer, alpha);
            return;
        }
        context.getMatrices().push();
        try {
            context.getMatrices().translate(0f, shift, 0f);
            original.call(instance, context, screenWidth, textRenderer, alpha);
        } finally {
            context.getMatrices().pop();
        }
    }
}