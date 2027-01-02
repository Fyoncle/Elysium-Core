package net.fyoncle.elysiumcore.custommenus;

import java.io.DataInputStream;
import java.io.IOException;

import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.MinecraftClient;

public record LogoBounds(int y, int width, int height) {

    public static int offset(int top, int bottom, int screenHeight) {
        int available = Math.max(0, screenHeight - MainMenu.BOTTOM_MARGIN - bottom);
        int fullTop = MainMenu.LOGO_H + MainMenu.GAP + MainMenu.LIFT;
        int spare = screenHeight - (bottom - top + fullTop);
        int target = (int) (spare * MainMenu.TOP_BIAS);
        if (target > MainMenu.TOP_MARGIN && top + available > fullTop + MainMenu.TOP_MARGIN)
            return Math.clamp(fullTop + target - top, 0, available);

        int space = screenHeight - bottom + MainMenu.TOP_MARGIN;
        int closest = Math.max(MainMenu.TOP_MARGIN, (int) ((space - available) * MainMenu.TOP_BIAS));
        int limit = (int) Math.ceil((closest + 1) / MainMenu.TOP_BIAS) - 1;
        return Math.clamp(space - limit, 0, available);
    }

    public static LogoBounds above(int buttonTop) {
        int bottom = buttonTop - MainMenu.GAP - MainMenu.LIFT;
        float scale = Math.clamp((bottom - MainMenu.TOP_MARGIN) / (float) MainMenu.LOGO_H, 0.3f, 1f);
        int width = Math.round(MainMenu.LOGO_W * scale);
        int height = Math.round(MainMenu.LOGO_H * scale);

        try (DataInputStream stream = new DataInputStream(
                MinecraftClient.getInstance().getResourceManager().open(Textures.MENU_LOGO))) {
            if (stream.readLong() == 0x89504E470D0A1A0AL
                    && stream.readInt() == 13
                    && stream.readInt() == 0x49484452) {
                int imageWidth = stream.readInt();
                int imageHeight = stream.readInt();

                if (imageWidth > 0 && imageHeight > 0
                        && imageWidth * 350L != imageHeight * 1028L) {
                    double fit = Math.min((double) width / imageWidth,
                            (double) height / imageHeight);
                    width = Math.max(1, (int) Math.round(imageWidth * fit));
                    height = Math.max(1, (int) Math.round(imageHeight * fit));
                }
            }
        } catch (IOException ignored) {
        }

        return new LogoBounds(Math.max(MainMenu.TOP_MARGIN, bottom - height), width, height);
    }
}