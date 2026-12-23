package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.resource.DefaultClientResourcePackProvider;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourcePackProvider;

// Fixing https://github.com/aspctt/paxi-extra/issues/1
@Mixin(ResourcePackManager.class)
public abstract class PaxiExtraResourcePackOrderMixin {

    @Shadow
    @Final
    private Set<ResourcePackProvider> providers;

    @Shadow
    private Map<String, ResourcePackProfile> profiles;

    @WrapMethod(method = "buildEnabledProfiles")
    private List<ResourcePackProfile> elysiumcore$restoreFabricPackOrder(
            Collection<String> enabledNames,
            Operation<List<ResourcePackProfile>> original) {
        List<ResourcePackProfile> enabled = original.call(enabledNames);

        if (!providers.stream().anyMatch(DefaultClientResourcePackProvider.class::isInstance)
                || !ElysiumCoreConfig.config.compatibility.paxiExtraResourcePackOrderFix) {
            return enabled;
        }

        List<ResourcePackProfile> corrected = new ArrayList<>(enabled);
        ModResourcePackUtil.refreshAutoEnabledPacks(corrected, profiles);
        return List.copyOf(corrected);
    }
}
