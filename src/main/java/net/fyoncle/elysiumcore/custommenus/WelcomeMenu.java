package net.fyoncle.elysiumcore.custommenus;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.utility.constants.Constants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Util;

public class WelcomeMenu extends StartupScreen {
    private static final int BUTTON_W = 100;
    private static final int BUTTON_H = 20;
    private static final int BUTTON_GAP = 4;
    private static final int GOLD = 0xFFAA00;

    public WelcomeMenu(Screen parent) {
        super(parent);
    }

    @Override
    protected void init() {
        super.init();
        addSection(Text.translatable("elysiumcore.welcomescreen.thanks"), GOLD);
        addSection(Text.translatable("elysiumcore.welcomescreen.wiki"), Colors.WHITE);
        addSection(Text.translatable("elysiumcore.welcomescreen.accessibility"), Colors.WHITE);
        addSection(Text.translatable("elysiumcore.welcomescreen.multiplayer"), Colors.WHITE);

        int buttonW = Math.min(BUTTON_W, width - 2 * StartupLayout.EDGE);
        boolean sideBySide = width >= 2 * buttonW + BUTTON_GAP + 2 * StartupLayout.EDGE;
        int buttonY = layoutButtons(sideBySide ? BUTTON_H : 2 * BUTTON_H + BUTTON_GAP);
        int wikiX = (width - (sideBySide ? 2 * buttonW + BUTTON_GAP : buttonW)) / 2;
        int startedX = sideBySide ? wikiX + buttonW + BUTTON_GAP : wikiX;
        int startedY = sideBySide ? buttonY : buttonY + BUTTON_H + BUTTON_GAP;

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("elysiumcore.welcomescreen.button_wiki"),
                button -> Util.getOperatingSystem().open(Constants.Links.WIKI_LINK))
                .dimensions(wikiX, buttonY, buttonW, BUTTON_H)
                .build());
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("elysiumcore.welcomescreen.button_get_started"),
                button -> {
                    ElysiumCoreConfig.config.state.seenWelcomeScreen = true;
                    ElysiumCoreConfig.config.save();
                    this.close();
                })
                .dimensions(startedX, startedY, buttonW, BUTTON_H)
                .build());
    }
}