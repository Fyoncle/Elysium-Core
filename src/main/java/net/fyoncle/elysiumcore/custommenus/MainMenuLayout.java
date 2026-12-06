package net.fyoncle.elysiumcore.custommenus;

import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants;
import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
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

    public static void apply(Screen screen) {
        if (!ElysiumCoreConfig.config.cosmetic.doCustomMainMenu)
            return;

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuButtons)
            addLinkButtons(screen);

        if (ElysiumCoreConfig.config.cosmetic.doAffiliateButton)
            addAffiliateRow(screen);

        if (ElysiumCoreConfig.config.cosmetic.doCustomMainMenuLogo)
            centerMenu(screen);
    }

    private static void addLinkButtons(Screen screen) {
        ButtonWidget options = find(screen, "menu.options");
        ButtonWidget quit = find(screen, "menu.quit");

        if (options != null) {
            int x = options.getX() - 2 * (MainMenu.ICON_GAP + MainMenu.ICON_SIZE);
            addLinkButton(screen, x, options.getY(),
                    Textures.WIKI_BUTTON_UNFOCUSED_TEXTURE, Textures.WIKI_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.WIKI_LINK, "elysiumcore.tooltip.wiki");
        }
        if (quit != null) {
            int x = quit.getX() + quit.getWidth() + 2 * MainMenu.ICON_GAP + MainMenu.ICON_SIZE;
            addLinkButton(screen, x, quit.getY(),
                    Textures.DISCORD_BUTTON_UNFOCUSED_TEXTURE, Textures.DISCORD_BUTTON_FOCUSED_TEXTURE,
                    Constants.Links.DISCORD_LINK, "elysiumcore.tooltip.discord");
        }
    }

    private static void addAffiliateRow(Screen screen) {
        ButtonWidget singleplayer = find(screen, "menu.singleplayer");
        ButtonWidget anchor = find(screen, "menu.multiplayer");
        ButtonWidget options = find(screen, "menu.options");
        ButtonWidget quit = find(screen, "menu.quit");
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
        int deficit = bottomAfter - (screen.height - MainMenu.BOTTOM_MARGIN);
        if (deficit > 0) {
            if (firstY - deficit < MainMenu.AFFILIATE_MIN_TOP)
                return;
            shiftUp = deficit;
        }

        shift(screen, anchorY + 1, lastRowY, step);
        shift(screen, firstY, lastRowY + step, -shiftUp);

        ButtonWidget button = ButtonWidget.builder(Text.translatable("elysiumcore.affiliate"),
                b -> ConfirmLinkScreen.open(screen, Constants.Links.AFFILIATE_LINK))
                .dimensions(anchor.getX(), anchorY - shiftUp + step, anchor.getWidth(), anchor.getHeight())
                .build();
        add(screen, button);
    }

    private static void centerMenu(Screen screen) {
        ButtonWidget singleplayer = find(screen, "menu.singleplayer");
        ButtonWidget options = find(screen, "menu.options");
        ButtonWidget quit = find(screen, "menu.quit");
        if (singleplayer == null || options == null || quit == null)
            return;

        int blockTop = singleplayer.getY();
        int top = blockTop - MainMenu.LOGO_BLOCK;
        int bottom = Math.max(options.getY() + options.getHeight(), quit.getY() + quit.getHeight());

        int dy = Math.min((int) ((screen.height - (bottom - top)) * MainMenu.TOP_BIAS) - top,
                screen.height - MainMenu.BOTTOM_MARGIN - bottom);
        if (dy <= 0)
            return;

        shift(screen, blockTop, bottom - 1, dy);
    }

    private static void shift(Screen screen, int minY, int maxY, int dy) {
        if (dy == 0)
            return;
        for (Element child : screen.children()) {
            if (child instanceof ClickableWidget widget && widget.getY() >= minY && widget.getY() <= maxY) {
                widget.setY(widget.getY() + dy);
            }
        }
    }

    private static ButtonWidget find(Screen screen, String translationKey) {
        for (Element child : screen.children()) {
            if (child instanceof ButtonWidget button
                    && button.getMessage().getContent() instanceof TranslatableTextContent content
                    && content.getKey().equals(translationKey)) {
                return button;
            }
        }
        return null;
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