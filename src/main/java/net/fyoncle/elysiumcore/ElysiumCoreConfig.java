package net.fyoncle.elysiumcore;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import net.minecraft.util.Identifier;

public class ElysiumCoreConfig extends Config {
    public static ElysiumCoreConfig config = ConfigApiJava.registerAndLoadConfig(ElysiumCoreConfig::new,
            RegisterType.CLIENT);

    public Cosmetic cosmetic = new Cosmetic();
    public Compatibility compatibility = new Compatibility();
    public State state = new State();

    public ElysiumCoreConfig() {
        super(Identifier.of(ElysiumCoreClient.MOD_ID, "config"));
    }

    public boolean registerElysiumCoreResourcePack = true;
    public boolean registerElysiumCoreDataPack = true;

    public static class Cosmetic extends ConfigSection {
        public boolean doCustomTaskbarIcon = true;
        public boolean doCustomMainMenu = true;
        public boolean doCustomMainMenuLogo = true;
        public boolean doCustomMainMenuButtons = true;
        public boolean doCustomWindowTitle = true;
        public boolean doCustomCreateWorldLayout = true;
        public boolean doAffiliateButton = true;
        public boolean doCenteredScreens = true;
        public boolean doEntityOutlines = true;
        public boolean doGlowingFlowers = true;
        public boolean doHeadHurtFlash = true;
        public boolean doHideWorldVersion = true;
        public boolean doWorldListColors = true;
        public int recipeButtonX = 0;
        public int recipeButtonY = 0;
    }

    public static class Compatibility extends ConfigSection {
        public boolean particleInteractionsZFightFix = true;
        public boolean superbSteedsAttributesFix = true;
        public boolean witherSkeletonHorseModifier = true;
        public boolean inmisAddonTrinketsTintFix = true;
        public boolean simpleArmorHudHideTrinkets = true;
        public boolean tideHookCullingFix = true;
        public boolean turnFriendsAndFoesIceologerToDrodisIllagers = true;
        public boolean bookshelfInspectorHideEnchantLevels = true;
        public boolean heldItemInfoHideBookEnchantLevels = true;
        public int heldItemInfoMountedVerticalOffset = 20;
        public boolean enchantmentInsightsHideBookEnchantLevels = true;
        public boolean snowySpiritCookieRecipeViewerFix = true;
        public boolean penchantHideBlockedEnchantments = true;
        public boolean penchantReArmEnchantments = true;
        public boolean undrinkableDimensionalTears = true;
        public boolean dimensionalTearsPortalWarning = true;
        public boolean dimensionalTearsEmiRecipes = true;
        public boolean asyncLocatorBrokenChestMapFix = true;
    }

    public static class State extends ConfigSection {
        public boolean disableRamWarningScreen = false;
        public boolean seenWelcomeScreen = false;
    }

    public static void init() {
    }
}