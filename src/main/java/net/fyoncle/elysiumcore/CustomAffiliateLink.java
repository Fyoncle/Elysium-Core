package net.fyoncle.elysiumcore;

import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

public final class CustomAffiliateLink {
    private static final String URL = "https://www.kinetichosting.com/modpacks/elysium-days/order";
    private static final int GAP = 4;
    private static final int MIN_TOP = 80;

    private static final String[] ANCHOR_KEYS = { "menu.multiplayer", "menu.singleplayer" };

    private static final String[] COLUMN_KEYS = { "menu.multiplayer", "menu.singleplayer" };

    private CustomAffiliateLink() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen))
                return;

            if (!ElysiumCoreConfig.config.cosmetic.showAffiliateLink)
                return;

            ButtonWidget anchor = findButton(screen, ANCHOR_KEYS);
            if (anchor == null)
                return;

            ButtonWidget ref = findButton(screen, COLUMN_KEYS);
            if (ref == null)
                ref = anchor;

            List<ClickableWidget> widgets = Screens.getButtons(screen);

            int step = ref.getHeight() + GAP;
            int colLeft = ref.getX();
            int colRight = ref.getX() + ref.getWidth();
            int anchorY = anchor.getY();

            int top = anchorY;
            int lowest = anchorY;
            for (ClickableWidget w : widgets) {
                boolean inColumn = w.getX() < colRight && w.getX() + w.getWidth() > colLeft;
                if (!inColumn || w.getHeight() != ref.getHeight())
                    continue;
                if (w.getY() < top)
                    top = w.getY();
                if (w.getY() > lowest)
                    lowest = w.getY();
            }

            int deficit = lowest + step + ref.getHeight() - (scaledHeight - 12);
            int shiftUp = 0;

            if (deficit > 0) {
                if (deficit > top - MIN_TOP)
                    return;
                shiftUp = deficit;
            }

            for (ClickableWidget w : widgets) {
                int y = w.getY();
                if (y < top || y > lowest)
                    continue;
                int newY = y - shiftUp;
                if (y > anchorY)
                    newY += step;
                w.setY(newY);
            }

            int buttonY = anchorY - shiftUp + step;

            Text label = Text.translatable("elysiumcore.affiliate");

            ButtonWidget button = ButtonWidget.builder(label, b -> ConfirmLinkScreen.open(screen, URL))
                    .dimensions(ref.getX(), buttonY, ref.getWidth(), ref.getHeight())
                    .build();

            widgets.add(button);
        });
    }

    private static ButtonWidget findButton(Screen screen, String[] keys) {
        for (String key : keys) {
            for (ClickableWidget w : Screens.getButtons(screen)) {
                if (w instanceof ButtonWidget b
                        && b.getMessage().getContent() instanceof TranslatableTextContent c
                        && c.getKey().equals(key)) {
                    return b;
                }
            }
        }
        return null;
    }
}