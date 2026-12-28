package net.fyoncle.elysiumcore.custommenus;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public final class MainMenuLayout {

    private MainMenuLayout() {
    }

    public interface LogoHost {
        void elysiumcore$setLogo(LogoBounds bounds);

        LogoBounds elysiumcore$getLogo();
    }

    public static LogoBounds currentLogo() {
        return MinecraftClient.getInstance().currentScreen instanceof LogoHost host
                ? host.elysiumcore$getLogo()
                : null;
    }

    public static void apply(Screen screen) {
        ElysiumCoreClientConfig.Cosmetic cfg = ElysiumCoreClientConfig.config.cosmetic;
        if (!cfg.doCustomMainMenu) {
            if (screen instanceof LogoHost host)
                host.elysiumcore$setLogo(null);
            return;
        }

        List<ClickableWidget> widgets = new ArrayList<>();
        ButtonWidget first = null, multiplayer = null, options = null, quit = null;
        for (Element child : screen.children()) {
            if (!(child instanceof ClickableWidget widget) || !widget.visible)
                continue;
            widgets.add(widget);
            if (widget instanceof ButtonWidget button
                    && button.getMessage().getContent() instanceof TranslatableTextContent text) {
                switch (text.getKey()) {
                    case "menu.singleplayer" -> first = button;
                    case "menu.multiplayer" -> multiplayer = button;
                    case "menu.options" -> options = button;
                    case "menu.quit" -> quit = button;
                }
            }
        }

        int top = first == null ? screen.height / 4 + 48 : first.getY();
        if (first != null && options != null && quit != null) {
            ButtonWidget anchor = multiplayer == null ? first : multiplayer;
            top = arrange(screen, widgets, top, anchor, options, quit, cfg);
        }
        if (screen instanceof LogoHost host)
            host.elysiumcore$setLogo(cfg.doCustomMainMenuLogo ? LogoBounds.above(top) : null);
        if (cfg.doCustomMainMenuButtons)
            addLinkButtons(screen, options, quit);
    }

    private static int arrange(Screen screen, List<ClickableWidget> widgets, int top, ButtonWidget anchor,
            ButtonWidget options, ButtonWidget quit, ElysiumCoreClientConfig.Cosmetic cfg) {
        int anchorY = anchor.getY();
        int last = Math.max(options.getY(), quit.getY());
        int bottom = Math.max(options.getY() + options.getHeight(), quit.getY() + quit.getHeight());
        if (anchorY < top || anchorY >= last)
            return top;

        int step = anchor.getHeight() + MainMenu.ROW_GAP;
        int lift = Math.max(0, bottom + step + MainMenu.BOTTOM_MARGIN - screen.height);
        boolean affiliate = cfg.doAffiliateButton && (lift == 0 || top - lift >= MainMenu.AFFILIATE_MIN_TOP);

        int padding = MainMenu.ICON_SIZE + MainMenu.ICON_GAP;
        int left = Math.min(anchor.getX(), options.getX()) - padding;
        int right = Math.max(anchor.getX() + anchor.getWidth(), quit.getX() + quit.getWidth()) + padding;

        int footerCompression = 0;
        if (!affiliate && options.getY() == quit.getY()) {
            int previousBottom = anchorY + anchor.getHeight();
            for (ClickableWidget widget : widgets) {
                int y = widget.getY();
                if (y >= anchorY && y < last
                        && y + widget.getHeight() <= last
                        && widget.getX() >= left
                        && widget.getX() + widget.getWidth() <= right
                        && widget.getHeight() == anchor.getHeight()
                        && widget.getWidth() >= options.getWidth()) {
                    previousBottom = Math.max(previousBottom, y + widget.getHeight());
                }
            }
            footerCompression = Math.max(0, last - previousBottom - MainMenu.ROW_GAP);
        }

        int dy = affiliate ? -lift : 0;
        if (cfg.doCustomMainMenuLogo)
            dy += LogoBounds.offset(top + dy, bottom - footerCompression + dy + (affiliate ? step : 0), screen.height);

        for (ClickableWidget widget : widgets) {
            int y = widget.getY();
            if (y < top || y > last || widget.getX() < left || widget.getX() + widget.getWidth() > right)
                continue;
            if (y == last || widget.getHeight() == anchor.getHeight())
                widget.setY(y + dy + (affiliate && y > anchorY ? step : 0)
                        - (y == last ? footerCompression : 0));
        }
        if (affiliate) {
            add(screen, ButtonWidget.builder(Text.translatable("elysiumcore.affiliate"),
                    b -> ConfirmLinkScreen.open(screen, cfg.affiliateLink))
                    .dimensions(anchor.getX(), anchorY + dy + step, anchor.getWidth(), anchor.getHeight())
                    .build());
        }
        return top + dy;
    }

    private static void addLinkButtons(Screen screen, ButtonWidget options, ButtonWidget quit) {
        if (options != null) {
            int x = options.getX() - 2 * (MainMenu.ICON_GAP + MainMenu.ICON_SIZE);
            addLinkButton(screen, x, options.getY(),
                    Textures.WIKI_BUTTON_UNFOCUSED_TEXTURE, Textures.WIKI_BUTTON_FOCUSED_TEXTURE,
                    ElysiumCoreClientConfig.config.cosmetic.wikiLink, "elysiumcore.tooltip.wiki");
        }
        if (quit != null) {
            int x = quit.getX() + quit.getWidth() + 2 * MainMenu.ICON_GAP + MainMenu.ICON_SIZE;
            addLinkButton(screen, x, quit.getY(),
                    Textures.DISCORD_BUTTON_UNFOCUSED_TEXTURE, Textures.DISCORD_BUTTON_FOCUSED_TEXTURE,
                    ElysiumCoreClientConfig.config.cosmetic.discordLink, "elysiumcore.tooltip.discord");
        }
    }

    private static void addLinkButton(Screen screen, int x, int y, Identifier unfocused, Identifier focused,
            String url, String labelKey) {
        Text label = Text.translatable(labelKey);
        TexturedButtonWidget button = new TexturedButtonWidget(
                x, y,
                MainMenu.ICON_SIZE, MainMenu.ICON_SIZE,
                new ButtonTextures(unfocused, focused),
                pressed -> Util.getOperatingSystem().open(url),
                label);
        button.setTooltip(Tooltip.of(label));
        add(screen, button);
    }

    private static void add(Screen screen, ClickableWidget widget) {
        List<ClickableWidget> buttons = Screens.getButtons(screen);
        buttons.add(widget);
    }
}