package net.fyoncle.elysiumcore.custommenus;

import java.io.IOException;
import java.io.InputStream;

import net.fyoncle.elysiumcore.utility.constants.Constants.MainMenu;
import net.fyoncle.elysiumcore.utility.constants.Textures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;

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

        try (InputStream stream = MinecraftClient.getInstance().getResourceManager().open(Textures.MENU_LOGO);
                NativeImage image = NativeImage.read(stream)) {
            int imageWidth = image.getWidth();
            int imageHeight = image.getHeight();

            if (imageWidth * 350L != imageHeight * 1028L) {
                double fit = Math.min((double) width / imageWidth, (double) height / imageHeight);
                width = Math.max(1, (int) Math.round(imageWidth * fit));
                height = Math.max(1, (int) Math.round(imageHeight * fit));
            }
        } catch (IOException ignored) {
        }

        return new LogoBounds(Math.max(MainMenu.TOP_MARGIN, bottom - height), width, height);
    }
}