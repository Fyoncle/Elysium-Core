package net.fyoncle.elysiumcore.utility.constants;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.MinecraftVersion;

public class Constants {

    public static class MainMenu {
        public static final int LOGO_W = 290;
        public static final int LOGO_H = 99;
        public static final int LIFT = 8;

        public static final int DIVIDER_PAD = 5;
        public static final int DIVIDER_THICKNESS = 2;
        public static final int DIVIDER_MAX_W = 160;
        public static final int DIVIDER_COLOR = 0x66FFFFFF;

        public static final int GAP = 2 * DIVIDER_PAD + DIVIDER_THICKNESS;
        public static final int LOGO_BLOCK = LOGO_H + GAP + LIFT;

        public static final int TOP_MARGIN = 4;
        public static final int BOTTOM_MARGIN = 14;
        public static final int VANILLA_LOGO_Y = 30;
        public static final float TOP_BIAS = 0.35f;

        public static int lastLogoY = VANILLA_LOGO_Y;
        public static int lastLogoW = 310;
        public static int lastLogoH = 44;

        public static final int ICON_SIZE = 20;
        public static final int ICON_GAP = 4;

        public static final int ROW_GAP = 4;
        public static final int AFFILIATE_MIN_TOP = 80;
    }

    public static class Links {
        public static final String DISCORD_LINK = "https://discord.gg/WFpDr7zY8Z";
        public static final String WIKI_LINK = "https://wiki.fyoncle.com/Elysium-Days-Wiki/gettingstarted/home/";
        public static final String RAM_GUIDE_LINK = "https://wiki.fyoncle.com/Elysium-Days-Wiki/guides/memoryallocation/";
        public static final String AFFILIATE_LINK = "https://www.kinetichosting.com/modpacks/elysium-days/order";
    }

    public static final String MOD_VERSION = FabricLoader.getInstance()
            .getModContainer("elysiumcore")
            .orElseThrow()
            .getMetadata()
            .getVersion()
            .getFriendlyString();

    public static class Core {
        public static final String CURRENT_MINECRAFT_VERSION = MinecraftVersion.CURRENT.getName();
        public static final String ELYSIUM_DAYS_WINDOW_TITLE = "Elysium Days " + MOD_VERSION + " - "
                + CURRENT_MINECRAFT_VERSION;
    }
}