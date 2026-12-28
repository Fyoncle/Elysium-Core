package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fabricmc.fabric.impl.resource.loader.FabricResourcePackProfile;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;

@Mixin(GameOptions.class)
public abstract class UnchangedResourcePackReloadMixin {

    @WrapOperation(method = "refreshResourcePacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePackProfile;isPinned()Z"))
    private boolean elysiumcore$excludeHiddenPacks(
            ResourcePackProfile profile, Operation<Boolean> original) {
        return original.call(profile)
                || (ElysiumCoreClientConfig.config.compatibility.unchangedResourcePackReloadFix
                        && ((FabricResourcePackProfile) profile).fabric_isHidden());
    }

    @WrapOperation(method = "refreshResourcePacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;reloadResources()Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Void> elysiumcore$skipUnchangedReload(
            MinecraftClient client, Operation<CompletableFuture<Void>> original,
            @Local(argsOnly = true) ResourcePackManager manager) {
        if (ElysiumCoreClientConfig.config.compatibility.unchangedResourcePackReloadFix
                && manager == client.getResourcePackManager()) {
            List<String> loaded = client.getResourceManager().streamResourcePacks()
                    .map(ResourcePack::getId)
                    .filter(id -> !id.equals("shapegen_generated"))
                    .toList();

            List<String> selected = manager.getEnabledProfiles().stream()
                    .map(ResourcePackProfile::getId)
                    .toList();

            if (loaded.equals(selected)) {
                return CompletableFuture.completedFuture(null);
            }
        }

        return original.call(client);
    }
}