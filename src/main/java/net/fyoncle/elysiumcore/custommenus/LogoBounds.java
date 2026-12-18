package net.fyoncle.elysiumcore.custommenus;

import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;

public record LogoBounds(int y, int width, int height) {

    public static LogoBounds above(int buttonTop) {
        int bottom = buttonTop - MainMenu.GAP - MainMenu.LIFT;
        float scale = Math.clamp((bottom - MainMenu.TOP_MARGIN) / (float) MainMenu.LOGO_H, 0.3f, 1f);
        int height = Math.round(MainMenu.LOGO_H * scale);
        return new LogoBounds(Math.max(MainMenu.TOP_MARGIN, bottom - height),
                Math.round(MainMenu.LOGO_W * scale), height);
    }
}