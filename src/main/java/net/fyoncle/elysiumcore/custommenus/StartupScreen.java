package net.fyoncle.elysiumcore.custommenus;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

abstract class StartupScreen extends Screen {
    private static final int LINE_HEIGHT = 11;
    private static final int LOGO_WIDTH = 1028;
    private static final int LOGO_HEIGHT = 350;
    private final Screen parent;
    private final List<Section> sections = new ArrayList<>();
    private StartupLayout layout;
    private int scroll;

    private record Section(List<OrderedText> lines, int color) {
    }

    StartupScreen(Screen parent) {
        super(Text.empty());
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        sections.clear();
        scroll = 0;
    }

    protected void addSection(Text message, int color) {
        int wrapWidth = Math.clamp(width - 24, 1, 400);
        sections.add(new Section(textRenderer.wrapLines(message, wrapWidth), color));
    }

    protected int layoutButtons(int buttonsHeight) {
        int lines = sections.stream().mapToInt(section -> section.lines.size()).sum();
        int textHeight = (lines + sections.size() - 1) * LINE_HEIGHT;
        int logoWidth = Math.min(257, Math.round(width * 0.55f));
        layout = StartupLayout.fit(height, logoWidth * LOGO_HEIGHT / LOGO_WIDTH, textHeight, buttonsHeight);
        return layout.buttonY();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int logoH = layout.logoHeight();
        if (logoH > 0) {
            int logoW = logoH * LOGO_WIDTH / LOGO_HEIGHT;
            context.drawTexture(Textures.MENU_LOGO, (width - logoW) / 2, layout.logoY(),
                    0f, 0f, logoW, logoH, logoW, logoH);
        }

        int bottom = layout.buttonY() - StartupLayout.GAP;
        context.enableScissor(0, layout.textY(), width, bottom);
        try {
            int y = layout.textY() - scroll;
            int half = Math.min(130, (width - 24) / 2);
            for (Section section : sections) {
                if (section != sections.getFirst()) {
                    context.fill(width / 2 - half, y + 5, width / 2 + half, y + 6, 0x66FFFFFF);
                    y += LINE_HEIGHT;
                }
                for (OrderedText line : section.lines) {
                    context.drawCenteredTextWithShadow(textRenderer, line, width / 2, y, section.color);
                    y += LINE_HEIGHT;
                }
            }
        } finally {
            context.disableScissor();
        }
        if (layout.maxScroll() > 0) {
            int view = bottom - layout.textY();
            int thumb = Math.max(4, view * view / (view + layout.maxScroll()));
            int y = layout.textY() + (view - thumb) * scroll / layout.maxScroll();
            context.fill(width - 6, y, width - 4, y + thumb, 0xAAFFFFFF);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (layout.maxScroll() == 0 || vertical == 0)
            return super.mouseScrolled(x, y, horizontal, vertical);
        scroll = Math.clamp(scroll - (int) Math.round(vertical * LINE_HEIGHT * 2), 0, layout.maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (layout.maxScroll() > 0 && (key == GLFW.GLFW_KEY_PAGE_UP || key == GLFW.GLFW_KEY_PAGE_DOWN)) {
            int page = Math.max(LINE_HEIGHT, layout.buttonY() - StartupLayout.GAP - layout.textY() - LINE_HEIGHT);
            scroll = Math.clamp(scroll + (key == GLFW.GLFW_KEY_PAGE_DOWN ? page : -page), 0, layout.maxScroll());
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void close() {
        client.setScreen(parent != null ? parent : new TitleScreen());
    }
}
