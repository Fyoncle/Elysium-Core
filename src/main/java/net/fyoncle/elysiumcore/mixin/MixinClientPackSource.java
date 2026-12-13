package net.fyoncle.elysiumcore.mixin;

import java.util.Optional;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.impl.resource.loader.ModNioResourcePack;
import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.ElysiumCore;
import net.minecraft.client.resource.DefaultClientResourcePackProvider;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourcePackPosition;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.VanillaResourcePackProvider;
import net.minecraft.text.Text;

@Mixin(VanillaResourcePackProvider.class)
public class MixinClientPackSource {

    @Inject(method = "register", at = @At("RETURN"))
    private void elysiumcore$registerPack(Consumer<ResourcePackProfile> consumer, CallbackInfo ci) {
        if (!((Object) this instanceof DefaultClientResourcePackProvider))
            return;

        FabricLoader.getInstance().getModContainer(ElysiumCore.MOD_ID).ifPresent(mod -> {
            String id = "elysiumcore:elysiumcore";

            ModNioResourcePack pack = ModNioResourcePack.create(
                    id, mod, "resourcepacks/elysiumcore",
                    ResourceType.CLIENT_RESOURCES, ResourcePackActivationType.ALWAYS_ENABLED, false);
            if (pack == null)
                return;

            ResourcePackInfo info = new ResourcePackInfo(
                    id, Text.literal("§fElysium §5Core"), ResourcePackSource.BUILTIN, Optional.empty());

            ResourcePackProfile.PackFactory factory = new ResourcePackProfile.PackFactory() {
                @Override
                public ResourcePack open(ResourcePackInfo i) {
                    return pack;
                }

                @Override
                public ResourcePack openWithOverlays(ResourcePackInfo i, ResourcePackProfile.Metadata meta) {
                    return pack;
                }
            };

            ResourcePackProfile profile = ResourcePackProfile.create(
                    info, factory, ResourceType.CLIENT_RESOURCES,
                    new ResourcePackPosition(true, ResourcePackProfile.InsertionPosition.TOP, true));

            if (profile != null)
                consumer.accept(profile);
        });
    }
}