package net.fyoncle.elysiumcore.custommenus;

import java.util.Locale;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.customwidgets.HoverableTextButton;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.gui.screen.AccessibilityOnboardingButtons;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextIconButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public class RamWarningMenu extends StartupScreen {
        private static final float BYTES_PER_GIB = 1024f * 1024 * 1024;
        private static final int BUTTON_HEIGHT = 20;
        private static final String PREFIX = "elysiumcore.ramwarningscreen.";

        public static float getAllocatedRam() {
                return Runtime.getRuntime().maxMemory() / BYTES_PER_GIB;
        }

        public RamWarningMenu(Screen parent) {
                super(parent);
        }

        @Override
        protected void init() {
                super.init();
                String ram = String.format(Locale.ROOT, "%.1f", getAllocatedRam());
                addSection(Text.translatable(PREFIX + "warning_line1", ram), Colors.RED);
                addSection(Text.literal(I18n.translate(PREFIX + "warning_line2",
                                ElysiumCoreClientConfig.config.cosmetic.minimumRam)), Colors.WHITE);
                addSection(Text.literal(I18n.translate(PREFIX + "warning_line3",
                                ElysiumCoreClientConfig.config.cosmetic.recommendedRam)), Colors.WHITE);

                int gap = height < 240 ? 2 : 5;
                int step = BUTTON_HEIGHT + gap;
                int y = layoutButtons(4 * step + BUTTON_HEIGHT);
                addButton(y, PREFIX + "button_open_guide",
                                Textures.OPEN_GUIDE_BUTTON_UNFOCUSED, Textures.OPEN_GUIDE_BUTTON_FOCUSED,
                                button -> {
                                        Util.getOperatingSystem()
                                                        .open(ElysiumCoreClientConfig.config.cosmetic.ramGuideLink);
                                        client.scheduleStop();
                                });
                addButton(y + step, PREFIX + "button_ignore",
                                Textures.IGNORE_BUTTON_UNFOCUSED, Textures.IGNORE_BUTTON_FOCUSED, button -> close());
                addButton(y + 2 * step, PREFIX + "button_dont_warn_again",
                                Textures.DONT_WARN_AGAIN_BUTTON_UNFOCUSED, Textures.DONT_WARN_AGAIN_BUTTON_FOCUSED,
                                button -> {
                                        ElysiumCoreClientConfig.config.state.disableRamWarningScreen = true;
                                        ElysiumCoreClientConfig.config.save();
                                        close();
                                });
                addButton(y + 3 * step, "menu.quit",
                                Textures.DEFAULT_BUTTON_UNFOCUSED, Textures.DEFAULT_BUTTON_FOCUSED,
                                button -> client.scheduleStop());
                TextIconButtonWidget language = addDrawableChild(AccessibilityOnboardingButtons.createLanguageButton(
                                BUTTON_HEIGHT, button -> client.setScreen(new LanguageOptionsScreen(
                                                this, client.options, client.getLanguageManager())),
                                true));
                language.setPosition((width - language.getWidth()) / 2, y + 4 * step);
        }

        private void addButton(int y, String key, Identifier normal, Identifier focused,
                        ButtonWidget.PressAction action) {
                int buttonWidth = Math.min(200, width - 2 * StartupLayout.EDGE);
                addDrawableChild(new HoverableTextButton((width - buttonWidth) / 2, y, buttonWidth, BUTTON_HEIGHT,
                                Text.translatable(key), normal, focused, action));
        }
}