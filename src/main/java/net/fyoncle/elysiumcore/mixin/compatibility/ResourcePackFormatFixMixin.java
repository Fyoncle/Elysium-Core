package net.fyoncle.elysiumcore.mixin.compatibility;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.metadata.PackResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataReader;

@Mixin(ResourcePackProfile.class)
public abstract class ResourcePackFormatFixMixin {

    @WrapOperation(method = "loadMetadata", at = @At(value = "INVOKE", target = "Lnet/minecraft/resource/ResourcePack;parseMetadata(Lnet/minecraft/resource/metadata/ResourceMetadataReader;)Ljava/lang/Object;", ordinal = 0))
    private static Object elysiumcore$fixPackFormat(ResourcePack pack,
            ResourceMetadataReader<?> reader, Operation<Object> original,
            @Local(argsOnly = true) int currentPackFormat) {

    if (currentPackFormat == 34
        && reader == PackResourceMetadata.SERIALIZER
        && ElysiumCoreClientConfig.config.compatibility.resourcePackFormatFix) {
            try {
                var supplier = pack.openRoot("pack.mcmeta");
                if (supplier != null) {
                    try (var input = new InputStreamReader(supplier.get(), StandardCharsets.UTF_8)) {
                        JsonObject metadata = JsonParser.parseReader(input).getAsJsonObject()
                                .getAsJsonObject("pack");

                        if (metadata != null && !metadata.has("pack_format")
                                && metadata.has("min_format") && metadata.has("max_format")) {
                            metadata.addProperty("pack_format", currentPackFormat);
                            return reader.fromJson(metadata);
                        }
                    }
                }
            } catch (IOException | RuntimeException ignored) {
            }
        }

        return original.call(pack, reader);
    }
}