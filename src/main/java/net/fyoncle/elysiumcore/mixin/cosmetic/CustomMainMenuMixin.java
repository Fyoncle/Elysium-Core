package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

@Mixin(value = TitleScreen.class, priority = 2000)
public class CustomMainMenuMixin extends Screen {

    @Unique
    private static final int ELYSIUMCORE$LOGO_BLOCK = 119;
    @Unique
    private static final int ELYSIUMCORE$ICON_SIZE = 20;
    @Unique
    private static final int ELYSIUMCORE$ICON_GAP = 4;
    @Unique
    private static final int ELYSIUMCORE$LOGO_W = 290;
    @Unique
    private static final int ELYSIUMCORE$LOGO_H = 99;
    @Unique
    private static final int ELYSIUMCORE$LIFT = 8;
    @Unique
    private static final float ELYSIUMCORE$TOP_BIAS = 0.35f;

    protected CustomMainMenuMixin(Text title) {
        super(title);
    }

    @Inject(at = @At("RETURN"), method = "init")
    private void elysiumcore$customizeMenu(CallbackInfo ci) {
        if (!ElysiumCoreConfig.config.cosmetic.doCustomMainMenu)
            return;

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuButtons)
            this.elysiumcore$addLinkButtons();

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo)
            this.elysiumcore$centerMenu();
    }

    @Unique
    private void elysiumcore$addLinkButtons() {
        ButtonWidget options = this.elysiumcore$find("menu.options");
        ButtonWidget quit = this.elysiumcore$find("menu.quit");

        if (options != null) {
            int x = options.getX() - 2 * (ELYSIUMCORE$ICON_GAP + ELYSIUMCORE$ICON_SIZE);
            this.elysiumcore$addLinkButton(x, options.getY(),
                    Textures.WIKI_BUTTON_UNFOCUSED_TEXTURE, Textures.WIKI_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.WIKI_LINK, "elysiumcore.tooltip.wiki");
        }
        if (quit != null) {
            int x = quit.getX() + quit.getWidth() + 2 * ELYSIUMCORE$ICON_GAP + ELYSIUMCORE$ICON_SIZE;
            this.elysiumcore$addLinkButton(x, quit.getY(),
                    Textures.DISCORD_BUTTON_UNFOCUSED_TEXTURE, Textures.DISCORD_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.DISCORD_LINK, "elysiumcore.tooltip.discord");
        }
    }

    @Unique
    private void elysiumcore$centerMenu() {
        ButtonWidget singleplayer = this.elysiumcore$find("menu.singleplayer");
        ButtonWidget options = this.elysiumcore$find("menu.options");
        ButtonWidget quit = this.elysiumcore$find("menu.quit");
        if (singleplayer == null || options == null || quit == null)
            return;

        int blockTop = singleplayer.getY();
        int top = blockTop - ELYSIUMCORE$LOGO_BLOCK;
        int bottom = Math.max(options.getY() + options.getHeight(), quit.getY() + quit.getHeight());

        int dy = Math.min((int) ((this.height - (bottom - top)) * ELYSIUMCORE$TOP_BIAS) - top,
                this.height - 14 - bottom);
        if (dy <= 0)
            return;

        for (Element child : this.children()) {
            if (child instanceof ClickableWidget widget
                    && widget.getY() >= blockTop && widget.getY() < bottom) {
                widget.setY(widget.getY() + dy);
            }
        }
    }

    @WrapOperation(method = "render", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/SplashTextRenderer;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/client/font/TextRenderer;I)V"))
    private void elysiumcore$shiftSplash(SplashTextRenderer instance, DrawContext context, int screenWidth,
            TextRenderer textRenderer, int alpha, Operation<Void> original) {
        int shift = 0;
        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenu
                && ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo) {
            ButtonWidget singleplayer = this.elysiumcore$find("menu.singleplayer");
            if (singleplayer != null)
                shift = Math.max(0, singleplayer.getY() - ELYSIUMCORE$LOGO_BLOCK - 30);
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

    @Unique
    private void elysiumcore$addLinkButton(int x, int y, Identifier unfocused, Identifier focused,
            String url, String labelKey) {
        Text label = Text.translatable(labelKey);
        TexturedButtonWidget button = new TexturedButtonWidget(
                x, y,
                ELYSIUMCORE$ICON_SIZE, ELYSIUMCORE$ICON_SIZE,
                new ButtonTextures(unfocused, focused),
                pressed -> Util.getOperatingSystem().open(url),
                label);
        button.setTooltip(Tooltip.of(label));
        this.addDrawableChild(button);
    }
}