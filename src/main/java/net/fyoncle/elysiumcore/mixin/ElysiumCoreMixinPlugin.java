package net.fyoncle.elysiumcore.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.compatibility.ClassicFarlandsPrecisionCanceller;

public final class ElysiumCoreMixinPlugin implements IMixinConfigPlugin {

    private static final Map<String, List<String>> REQUIRED_MODS = Map.ofEntries(
            Map.entry("compatibility.SnowUnderTreesGenerationMixin", List.of("snowrealmagic")),
            Map.entry("compatibility.SnowUnderTreesWeatherMixin", List.of("snowrealmagic")),
            Map.entry("compatibility.AsyncLocatorBreakDropScattererMixin", List.of("asynclocator")),
            Map.entry("compatibility.AsyncLocatorBreakFixMixin", List.of("asynclocator")),
            Map.entry("compatibility.WitherSkeletonHorseModifierMixin", List.of("bygonenether")),
            Map.entry("compatibility.SuperbSteedEntityAttributesFixMixin", List.of("superbsteeds")),
            Map.entry("compatibility.ParticleInteractionsFixMixin", List.of("eg_particle_interactions")),
            Map.entry("compatibility.UndrinkableDimensionalTearsMixin", List.of("dimensional_tears")),
            Map.entry("compatibility.TideHookCullingFixMixin", List.of("tide")),
            Map.entry("compatibility.IceologerRendererMixin", List.of("friendsandfoes")),
            Map.entry("compatibility.BookshelfInspectorNoEnchantLevelsMixin",
                    List.of("bookshelfinspector", "penchant")),
            Map.entry("compatibility.HeldItemInfoNoBookEnchantLevelsMixin", List.of("held-item-info", "penchant")),
            Map.entry("compatibility.HeldItemInfoMountedOffsetMixin", List.of("held-item-info")),
            Map.entry("compatibility.EnchantmentInsightsBookTrackerMixin", List.of("enchantmentinsights", "penchant")),
            Map.entry("compatibility.EnchantmentInsightsNoBookEnchantLevelsMixin",
                    List.of("enchantmentinsights", "penchant")),
            Map.entry("cosmetic.CreateWorldLayoutMixin", List.of("modernworldcreation")),
            Map.entry("cosmetic.BouncedHitboxMixin", List.of("bounced")),
            Map.entry("cosmetic.WorldPlayTimeShadowMixin", List.of("worldplaytime")),
            Map.entry("compatibility.EmiItemStackRenderMixin", List.of("emi", "snowyspirit")),
            Map.entry("compatibility.PenchantReliableRemoverMixin", List.of("penchant", "reliable_remover")),
            Map.entry("compatibility.PenchantReArmMixin", List.of("penchant", "rearm")),
            Map.entry("compatibility.FarmersKnivesItemSettingsMixin", List.of("farmersknives")),
            Map.entry("compatibility.SolLibSignBlockEntityTypeMixin", List.of("sollib")),
            Map.entry("compatibility.PingWheelPartyMixin", List.of("pingwheel", "openpartiesandclaims")),
            Map.entry("compatibility.VanillaBackportHorseSwimmingMixin", List.of("vanillabackport")),
            Map.entry("compatibility.AstrocraftSkyColorMixin", List.of("astrocraft")),
            Map.entry("compatibility.AstrocraftSunsetMixin", List.of("astrocraft")),
            Map.entry("compatibility.AstrocraftFogColorMixin", List.of("astrocraft")),
            Map.entry("cosmetic.HidePaxiResourcePacksMixin", List.of("paxi", "paxiextra")),
            Map.entry("compatibility.ClassicFarlandsPrecisionMixin", List.of("classicfarlands")),
            Map.entry("compatibility.ClassicFarlandsC2MEPerlinMixin", List.of("classicfarlands", "c2me")),
            Map.entry("accessor.PerlinNoiseSamplerInvoker", List.of("classicfarlands", "c2me")),
            Map.entry("compatibility.VoiceChatSingleplayerMixin", List.of("voicechat")),
            Map.entry("compatibility.LspEditLanButtonMixin", List.of("lanserverproperties")),
            Map.entry("compatibility.PunchyGingerbreadCookieMixin", List.of("snowyspirit", "punchy")),
            Map.entry("compatibility.CITResewnPotionConditionMixin", List.of("citresewn", "citresewn-defaults")),
            Map.entry("compatibility.EMIPotionBatchingMixin", List.of("emi")),
            Map.entry("compatibility.DramaticDoorsEveryCompatMixin", List.of("dramaticdoors", "everycomp")));

    private String mixinPackagePrefix = "";

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackagePrefix = mixinPackage.endsWith(".") ? mixinPackage : mixinPackage + ".";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(mixinPackagePrefix)) {
            return true;
        }

        String relativeName = mixinClassName.substring(mixinPackagePrefix.length());

        if ((relativeName.equals("compatibility.ClassicFarlandsPrecisionMixin")
                || relativeName.equals("compatibility.ClassicFarlandsC2MEPerlinMixin")
                || relativeName.equals("accessor.PerlinNoiseSamplerInvoker"))
                && !ClassicFarlandsPrecisionCanceller.ENABLED) {
            return false;
        }

        List<String> requiredMods = REQUIRED_MODS.get(relativeName);

        if (requiredMods == null) {
            return true;
        }

        FabricLoader loader = FabricLoader.getInstance();
        return requiredMods.stream().allMatch(loader::isModLoaded);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("connector") || loader.isModLoaded("neoforge")) {
            return List.of();
        }
        List<String> mixins = new java.util.ArrayList<>();
        if (loader.isModLoaded("vanillabackport")) {
            mixins.add("compatibility.VanillaBackportHorseSwimmingMixin");
        }
        if (loader.isModLoaded("bygonenether")) {
            mixins.add("compatibility.WitherSkeletonHorseModifierMixin");
        }
        if (loader.isModLoaded("dramaticdoors") && loader.isModLoaded("everycomp")) {
            mixins.add("compatibility.DramaticDoorsEveryCompatMixin");
        }
        return mixins;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}