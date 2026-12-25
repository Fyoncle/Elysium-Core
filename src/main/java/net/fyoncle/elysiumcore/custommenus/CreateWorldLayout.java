package net.fyoncle.elysiumcore.custommenus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.fyoncle.elysiumcore.utility.ScreenCentering;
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

    private final List<ClickableWidget> actions = new ArrayList<>();
    private Tab lastTab;

    public Tab[] prepare(Tab[] tabs, Consumer<ClickableWidget> add, int width, int height, boolean enabled) {
        invalidate();
        actions.clear();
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
        if (tab == lastTab || (!center && actions.isEmpty()))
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
            if (!actions.isEmpty() && EXPERIMENTS.equals(key(widget.getMessage()))) {
                widget.visible = false;
                widget.active = false;
                continue;
            }
            if (widget.getY() >= header && widget.getY() < footer)
                content.add(widget);
        }

        boolean showActions = !actions.isEmpty() && GAME.equals(key(tab.getTitle()));
        if (showActions)
            placeActions(content, width, header, footer, center);
        if (center)
            ScreenCentering.arrange(content, header, footer, false);
    }

    private void placeActions(List<ClickableWidget> content, int width, int header, int footer, boolean center) {
        int bottom = content.stream().mapToInt(widget -> widget.getY() + widget.getHeight()).max().orElse(header);
        int y = bottom + GAP;
        if (!center) {
            int height = actions.stream().mapToInt(ClickableWidget::getHeight).max().orElse(0);
            int top = content.stream().mapToInt(ClickableWidget::getY).min().orElse(header);
            int lift = Math.clamp(y + height + MARGIN - footer, 0, top - header);
            for (ClickableWidget widget : content)
                widget.setY(widget.getY() - lift);
            y -= lift;
        }
        int buttonWidth = (ROW_WIDTH - GAP) / 2;
        int x = (width - ROW_WIDTH) / 2;
        for (ClickableWidget action : actions) {
            action.setWidth(buttonWidth);
            action.setPosition(x, y);
            action.visible = true;
            content.add(action);
            x += buttonWidth + GAP;
        }
    }

    private static String key(Text text) {
        return text.getContent() instanceof TranslatableTextContent content ? content.getKey() : "";
    }
}