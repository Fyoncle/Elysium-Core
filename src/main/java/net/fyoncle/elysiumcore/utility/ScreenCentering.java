package net.fyoncle.elysiumcore.utility;

import java.util.ArrayList;
import java.util.List;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;

public final class ScreenCentering {

    private static final int LIFT = 12;
    private static final int MARGIN = 4;

    private ScreenCentering() {
    }

    public static final class State {
        private ClickableWidget anchor;
        private int anchorY;
    }

    public static void center(Screen screen, ThreePartsLayoutWidget layout, State state) {
        if (!ElysiumCoreConfig.config.cosmetic.doCenteredScreens)
            return;

        int footerTop = screen.height - layout.getFooterHeight();
        List<ClickableWidget> content = new ArrayList<>();
        ClickableWidget anchor = null;
        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (Element child : screen.children()) {
            if (child instanceof ClickableWidget widget && widget.visible && widget.getY() < footerTop) {
                content.add(widget);
                if (widget.getY() < top) {
                    top = widget.getY();
                    anchor = widget;
                }
                bottom = Math.max(bottom, widget.getY() + widget.getHeight());
            }
        }
        if (anchor == null)
            return;
        if (anchor == state.anchor && anchor.getY() == state.anchorY)
            return;

        int blockHeight = bottom - top;
        if (blockHeight + 2 * MARGIN >= footerTop)
            return;

        int target = Math.max(MARGIN, (footerTop - blockHeight) / 2 - LIFT);
        int dy = target - top;
        if (dy <= 0)
            return;

        for (ClickableWidget widget : content)
            widget.setY(widget.getY() + dy);
        state.anchor = anchor;
        state.anchorY = anchor.getY();
    }
}