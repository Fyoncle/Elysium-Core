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
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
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

// High priority number = runs late, so it sees buttons added by other mods (Mod Menu etc.).
@Mixin(value = TitleScreen.class, priority = 2000)
public class CustomMainMenuMixin extends Screen {

    protected CustomMainMenuMixin(Text title) {
        super(title);
    }

    // One layout pass, in this order: icons, Kinetic row, then centering,
    // so the centering math sees every button that will be on screen.
    @Inject(at = @At("RETURN"), method = "init")
    private void elysiumcore$customizeMenu(CallbackInfo ci) {
        if (!ElysiumCoreConfig.config.cosmetic.doCustomMainMenu)
            return;

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuButtons)
            this.elysiumcore$addLinkButtons();

        if (ElysiumCoreConfig.config.cosmetic.doAffiliateButton)
            this.elysiumcore$addAffiliateRow();

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo)
            this.elysiumcore$centerMenu();
    }

    @Unique
    private void elysiumcore$addLinkButtons() {
        ButtonWidget options = this.elysiumcore$find("menu.options");
        ButtonWidget quit = this.elysiumcore$find("menu.quit");

        if (options != null) {
            int x = options.getX() - 2 * (MainMenu.ICON_GAP + MainMenu.ICON_SIZE);
            this.elysiumcore$addLinkButton(x, options.getY(),
                    Textures.WIKI_BUTTON_UNFOCUSED_TEXTURE, Textures.WIKI_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.WIKI_LINK, "elysiumcore.tooltip.wiki");
        }
        if (quit != null) {
            int x = quit.getX() + quit.getWidth() + 2 * MainMenu.ICON_GAP + MainMenu.ICON_SIZE;
            this.elysiumcore$addLinkButton(x, quit.getY(),
                    Textures.DISCORD_BUTTON_UNFOCUSED_TEXTURE, Textures.DISCORD_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.DISCORD_LINK, "elysiumcore.tooltip.discord");
        }
    }

    // Adds the Kinetic Hosting button under Multiplayer and pushes the rows below
    // it down.
    // On short screens the whole block is lifted to make room, or the button is
    // skipped.
    @Unique
    private void elysiumcore$addAffiliateRow() {
        ButtonWidget singleplayer = this.elysiumcore$find("menu.singleplayer");
        ButtonWidget anchor = this.elysiumcore$find("menu.multiplayer");
        ButtonWidget options = this.elysiumcore$find("menu.options");
        ButtonWidget quit = this.elysiumcore$find("menu.quit");
        if (anchor == null)
            anchor = singleplayer;
        if (singleplayer == null || anchor == null || options == null || quit == null)
            return;

        int step = anchor.getHeight() + MainMenu.ROW_GAP;
        int firstY = singleplayer.getY();
        int anchorY = anchor.getY();
        int lastRowY = Math.max(options.getY(), quit.getY());
        int bottomAfter = Math.max(options.getY() + options.getHeight(), quit.getY() + quit.getHeight()) + step;

        int shiftUp = 0;
        int deficit = bottomAfter - (this.height - MainMenu.BOTTOM_MARGIN);
        if (deficit > 0) {
            if (firstY - deficit < MainMenu.AFFILIATE_MIN_TOP)
                return;
            shiftUp = deficit;
        }

        // Rows below the anchor move down one step, then the whole block moves up if
        // needed.
        this.elysiumcore$shift(anchorY + 1, lastRowY, step);
        this.elysiumcore$shift(firstY, lastRowY + step, -shiftUp);

        ButtonWidget button = ButtonWidget.builder(Text.translatable("elysiumcore.affiliate"),
                b -> ConfirmLinkScreen.open(this, Constants.Links.AFFILIATE_LINK))
                .dimensions(anchor.getX(), anchorY - shiftUp + step, anchor.getWidth(), anchor.getHeight())
                .build();
        this.addDrawableChild(button);
    }

    @Unique
    private void elysiumcore$centerMenu() {
        ButtonWidget singleplayer = this.elysiumcore$find("menu.singleplayer");
        ButtonWidget options = this.elysiumcore$find("menu.options");
        ButtonWidget quit = this.elysiumcore$find("menu.quit");
        if (singleplayer == null || options == null || quit == null)
            return;

        int blockTop = singleplayer.getY();
        int top = blockTop - MainMenu.LOGO_BLOCK;
        int bottom = Math.max(options.getY() + options.getHeight(), quit.getY() + quit.getHeight());

        int dy = Math.min((int) ((this.height - (bottom - top)) * MainMenu.TOP_BIAS) - top,
                this.height - MainMenu.BOTTOM_MARGIN - bottom);
        if (dy <= 0)
            return;

        this.elysiumcore$shift(blockTop, bottom - 1, dy);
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
    private void elysiumcore$shift(int minY, int maxY, int dy) {
        if (dy == 0)
            return;
        for (Element child : this.children()) {
            if (child instanceof ClickableWidget widget && widget.getY() >= minY && widget.getY() <= maxY) {
                widget.setY(widget.getY() + dy);
            }
        }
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
                MainMenu.ICON_SIZE, MainMenu.ICON_SIZE,
                new ButtonTextures(unfocused, focused),
                pressed -> Util.getOperatingSystem().open(url),
                label);
        button.setTooltip(Tooltip.of(label));
        this.addDrawableChild(button);
    }
}