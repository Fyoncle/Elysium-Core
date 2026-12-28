package net.fyoncle.elysiumcore;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.api.SaveType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import net.minecraft.util.Identifier;

public class ElysiumCoreCommonConfig extends Config {
    public static ElysiumCoreCommonConfig config = ConfigApiJava.registerAndLoadConfig(
            ElysiumCoreCommonConfig::new, RegisterType.BOTH);

    @RequiresAction(action = Action.RESTART)
    public boolean registerElysiumCoreDataPack = true;

    @RequiresAction(action = Action.RESTART)
    public boolean doGlowingFlowers = true;

    public Compatibility compatibility = new Compatibility();

    public ElysiumCoreCommonConfig() {
        super(Identifier.of(ElysiumCoreCommon.MOD_ID, "common"));
    }

    @Override
    public SaveType saveType() {
        return SaveType.OVERWRITE;
    }

    public static class Compatibility extends ConfigSection {
        public boolean snowUnderTrees = true;
        public boolean superbSteedsAttributesFix = true;
        public boolean witherSkeletonHorseModifier = true;
        public boolean penchantHideBlockedEnchantments = true;
        public boolean penchantReArmEnchantments = true;
        public boolean undrinkableDimensionalTears = true;
        public boolean dimensionalTearsPortalWarning = true;
        public boolean asyncLocatorBrokenChestMapFix = true;
        public boolean pingWheelPartyIntegration = true;
        public boolean vanillaBackportHorseSwimming = true;

        @RequiresAction(action = Action.RESTART)
        public boolean farmersKnivesItemSettingsFix = true;

        @RequiresAction(action = Action.RESTART)
        public boolean solLibSignBlockEntityTypeFix = true;

        @RequiresAction(action = Action.RESTART)
        public boolean classicFarlandsC2meFix = true;

        @RequiresAction(action = Action.RESTART)
        public boolean dramaticDoorsEveryCompatFix = true;
    }

    public static void init() {
    }
}
