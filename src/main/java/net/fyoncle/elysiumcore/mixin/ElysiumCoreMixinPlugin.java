package net.fyoncle.elysiumcore.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.fabricmc.loader.api.FabricLoader;

public final class ElysiumCoreMixinPlugin implements IMixinConfigPlugin {

    private static final Map<String, List<String>> REQUIRED_MODS = Map.ofEntries(
            Map.entry("compatibility.AsyncLocatorBreakDropScattererMixin", List.of("asynclocator")),
            Map.entry("compatibility.AsyncLocatorBreakFixMixin", List.of("asynclocator")),
            Map.entry("compatibility.WitherSkeletonHorseModifierMixin", List.of("eternalnether")),
            Map.entry("compatibility.SuperbSteedEntityAttributesFixMixin", List.of("superbsteeds")),
            Map.entry("compatibility.ParticleInteractionsFixMixin", List.of("eg_particle_interactions")),
            Map.entry("compatibility.InmisAddonTrinketsTintFixMixin", List.of("inmis", "inmisaddon", "trinkets")),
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
            Map.entry("compatibility.PenchantReArmMixin", List.of("penchant", "rearm")));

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
        String name = mixinClassName.substring(mixinPackagePrefix.length());
        // -Delysiumcore.surfaceOpt=false turns the worldgen mixins off for A/B testing.
        if (name.startsWith("worldgen.")) {
            return !"false".equals(System.getProperty("elysiumcore.surfaceOpt"));
        }
        if (name.equals("compatibility.ModernFixInjectedModelsMixin")) {
            return isDynamicResourcesEnabled();
        }
        List<String> requiredMods = REQUIRED_MODS.get(name);
        if (requiredMods == null) {
            return true;
        }
        FabricLoader loader = FabricLoader.getInstance();
        return requiredMods.stream().allMatch(loader::isModLoaded);
    }

    // Reflection, so ModernFix is not a build dependency.
    private static boolean isDynamicResourcesEnabled() {
        if (!FabricLoader.getInstance().isModLoaded("modernfix")) {
            return false;
        }
        try {
            Class<?> plugin = Class.forName("org.embeddedt.modernfix.core.ModernFixMixinPlugin");
            Object instance = plugin.getField("instance").get(null);
            return (boolean) plugin.getMethod("isOptionEnabled", String.class)
                    .invoke(instance, "perf.dynamic_resources.ModelManagerMixin");
        } catch (ReflectiveOperationException e) {
            return false;
        }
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
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}