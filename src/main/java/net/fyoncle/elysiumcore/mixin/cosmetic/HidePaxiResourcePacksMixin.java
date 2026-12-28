package net.fyoncle.elysiumcore.mixin.cosmetic;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.yungnickyoung.minecraft.paxi.PaxiPackSource;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.screen.pack.ResourcePackOrganizer;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;

@Mixin(PackScreen.class)
public abstract class HidePaxiResourcePacksMixin {

    @Unique
    private boolean elysiumcore$isResourcePackScreen;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void elysiumcore$checkPackManager(
            ResourcePackManager manager,
            Consumer<ResourcePackManager> applier,
            Path directory, Text title, CallbackInfo ci) {
        elysiumcore$isResourcePackScreen = manager == MinecraftClient.getInstance().getResourcePackManager();
    }

    @ModifyVariable(method = "updatePackList", at = @At("HEAD"), argsOnly = true)
    private Stream<ResourcePackOrganizer.Pack> elysiumcore$hidePaxiPacks(
            Stream<ResourcePackOrganizer.Pack> packs) {
        if (!elysiumcore$isResourcePackScreen
                || !ElysiumCoreClientConfig.config.cosmetic.hidePaxiResourcePacks) {
            return packs;
        }
        return packs.filter(pack -> pack.getSource() != PaxiPackSource.PACK_SOURCE_PAXI);
    }
}