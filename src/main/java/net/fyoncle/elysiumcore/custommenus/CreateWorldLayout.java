package net.fyoncle.elysiumcore.custommenus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.tab.Tab;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

public final class CreateWorldLayout {
    private static final String GAME = "createWorld.tab.game.title";
    private static final String MORE = "createWorld.tab.more.title";
    private static final String EXPERIMENTS = "selectWorld.experiments";
    private static final List<String> ACTIONS = List.of("selectWorld.gameRules", "selectWorld.dataPacks");
    private static final int ROW_WIDTH = 308;
    private static final int GAP = 8;
    private static final int MARGIN = 4;
    private static final int LIFT = 12;

    private final List<ClickableWidget> actions = new ArrayList<>();
    private boolean customLayout;
    private Tab lastTab;

    public Tab[] prepare(Tab[] tabs, Consumer<ClickableWidget> add, int width, int height, boolean enabled) {
        invalidate();
        actions.clear();
        customLayout = enabled;
        if (!enabled || width < ROW_WIDTH + 2 * MARGIN || height < 240
                || Arrays.stream(tabs).noneMatch(tab -> GAME.equals(key(tab.getTitle()))))
            return tabs;

        for (Tab tab : tabs) {
            if (!MORE.equals(key(tab.getTitle())))
                continue;

            List<ClickableWidget> buttons = new ArrayList<>();
            tab.forEachChild(button -> {
                if (!EXPERIMENTS.equals(key(button.getMessage())))
                    buttons.add(button);
            });
            List<String> keys = buttons.stream().map(button -> key(button.getMessage())).toList();
            if (keys.size() != ACTIONS.size() || !keys.containsAll(ACTIONS))
                return tabs;

            for (String action : ACTIONS) {
                ClickableWidget button = buttons.get(keys.indexOf(action));
                button.visible = false;
                add.accept(button);
                actions.add(button);
            }
            return Arrays.stream(tabs).filter(candidate -> candidate != tab).toArray(Tab[]::new);
        }
        return tabs;
    }

    public void invalidate() {
        lastTab = null;
    }

    public void update(Tab tab, List<? extends Element> children, int width, int header, int footer, boolean center) {
        if (tab == lastTab || (!center && !customLayout))
            return;
        lastTab = tab;
        for (ClickableWidget action : actions)
            action.visible = false;
        if (tab == null)
            return;

        List<ClickableWidget> content = new ArrayList<>();
        for (Element child : children) {
            if (!(child instanceof ClickableWidget widget) || !widget.visible)
                continue;
            if (customLayout && EXPERIMENTS.equals(key(widget.getMessage()))) {
                widget.visible = false;
                widget.active = false;
                continue;
            }
            if (widget.getY() >= header && widget.getY() < footer)
                content.add(widget);
        }

        int top = content.stream().mapToInt(ClickableWidget::getY).min().orElse(header);
        int bottom = content.stream().mapToInt(widget -> widget.getY() + widget.getHeight()).max().orElse(top);
        boolean showActions = !actions.isEmpty() && GAME.equals(key(tab.getTitle()));
        if (showActions)
            bottom = placeActions(content, width, bottom + GAP);

        if (center || (showActions && bottom > footer - MARGIN)) {
            int dy = targetTop(header, footer, bottom - top, center) - top;
            for (ClickableWidget widget : content)
                widget.setY(widget.getY() + dy);
        }
    }

    private int placeActions(List<ClickableWidget> content, int width, int y) {
        int buttonWidth = (ROW_WIDTH - GAP) / 2;
        int x = (width - ROW_WIDTH) / 2;
        int bottom = y;
        for (ClickableWidget action : actions) {
            action.setWidth(buttonWidth);
            action.setPosition(x, y);
            action.visible = true;
            content.add(action);
            bottom = Math.max(bottom, y + action.getHeight());
            x += buttonWidth + GAP;
        }
        return bottom;
    }

    static int targetTop(int header, int footer, int height, boolean center) {
        int space = footer - header - height;
        if (space < 2 * MARGIN)
            return header + Math.max(0, space / 2);
        return center ? header + Math.max(MARGIN, space / 2 - LIFT) : footer - height - MARGIN;
    }

    private static String key(Text text) {
        return text.getContent() instanceof TranslatableTextContent content ? content.getKey() : "";
    }
}