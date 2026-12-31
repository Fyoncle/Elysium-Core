package net.fyoncle.elysiumcore;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import net.minecraft.util.Identifier;

public class ElysiumCoreClientConfig extends Config {
    public static ElysiumCoreClientConfig config = ConfigApiJava.registerAndLoadConfig(ElysiumCoreClientConfig::new,
            RegisterType.CLIENT);

    public Cosmetic cosmetic = new Cosmetic();
    public Compatibility compatibility = new Compatibility();
    public State state = new State();

    public ElysiumCoreClientConfig() {
        super(Identifier.of(ElysiumCoreClient.MOD_ID, "client"));
    }

    public boolean registerElysiumCoreResourcePack = true;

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
        public boolean doHeadHurtFlash = true;
        public boolean doHideWorldVersion = true;
        public boolean doWorldListColors = true;
        public boolean hidePaxiResourcePacks = true;
        public boolean hideGameMenuTitle = true;
        public int recipeButtonX = 0;
        public int recipeButtonY = 0;
        public int minimumRam = 5;
        public int recommendedRam = 6;
        public String discordLink = "https://discord.gg/WFpDr7zY8Z";
        public String wikiLink = "https://wiki.fyoncle.com/Elysium-Days-Wiki/gettingstarted/home/";
        public String ramGuideLink = "https://wiki.fyoncle.com/Elysium-Days-Wiki/guides/memoryallocation/";
        public String affiliateLink = "https://www.kinetichosting.com/modpacks/elysium-days/order";
    }

    public static class Compatibility extends ConfigSection {
        public boolean particleInteractionsZFightFix = true;
        public boolean tideHookCullingFix = true;

        @RequiresAction(action = Action.RESTART)
        public boolean turnFriendsAndFoesIceologerToDrodisIllagers = true;

        @RequiresAction(action = Action.RESTART)
        public boolean icebergTooltipIsolation = true;

        public boolean bookshelfInspectorHideEnchantLevels = true;
        public boolean heldItemInfoHideBookEnchantLevels = true;
        public int heldItemInfoMountedVerticalOffset = 20;
        public boolean enchantmentInsightsHideBookEnchantLevels = true;
        public boolean astrocraftSkyColorFix = true;
        public boolean unchangedResourcePackReloadFix = true;
        public boolean snowySpiritCookieRecipeViewerFix = true;
        public boolean snowySpiritCookiePunchyFix = true;
        public boolean dimensionalTearsEmiRecipes = true;
        public boolean choppersDelightEmiRecipes = true;
        public boolean vanillaBackportBundleEmiRecipes = true;
        public boolean resourcePackFormatFix = true;
        public boolean disableVoiceChatInSingleplayer = true;
        public boolean lspEditLanButton = true;
        public boolean citResewnPotionOptimization = true;
        public boolean emiPotionBatching = true;
    }

    public static class State extends ConfigSection {
        public boolean disableRamWarningScreen = false;
        public boolean seenWelcomeScreen = false;
    }

    public static void init() {
    }
}