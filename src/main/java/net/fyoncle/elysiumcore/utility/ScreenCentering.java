package net.fyoncle.elysiumcore.utility;

import java.util.ArrayList;
import java.util.List;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;

public final class ScreenCentering {

    private static final int LIFT = 12;
    private static final int MARGIN = 4;

    private ScreenCentering() {
    }

    public static int centeredTop(int header, int footer, int height) {
        int space = footer - header - height;
        if (space < 2 * MARGIN)
            return header + Math.max(0, space / 2);
        return header + Math.max(MARGIN, listPadding(space));
    }

    public static int listPadding(int space) {
        return Math.max(0, space / 2 - LIFT);
    }

    public static void center(Screen screen, ThreePartsLayoutWidget layout) {
        if (!ElysiumCoreClientConfig.config.cosmetic.doCenteredScreens)
            return;

        int footer = screen.height - layout.getFooterHeight();
        List<ClickableWidget> content = new ArrayList<>();
        for (Element child : screen.children()) {
            if (child instanceof ClickableWidget widget && widget.visible && widget.getY() < footer)
                content.add(widget);
        }
        arrange(content, 0, footer, false);
    }

    public static void arrange(List<ClickableWidget> content, int header, int footer, boolean pause) {
        if (content.isEmpty())
            return;
        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (ClickableWidget widget : content) {
            top = Math.min(top, widget.getY());
            bottom = Math.max(bottom, widget.getY() + widget.getHeight());
        }
        int height = bottom - top;
        if (pause && height > footer - header)
            return;
        int target = pause ? header + (footer - header - height) / 2 : centeredTop(header, footer, height);
        if (target == top)
            return;
        for (ClickableWidget widget : content)
            widget.setY(widget.getY() + target - top);
    }
}