package net.fyoncle.elysiumcore.mixin.compatibility;

import java.io.BufferedReader;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;

import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

/**
 * Backport of ModernFix commit 4afcb0cf to Fabric: dynamic resources must read
 * models from the
 * resource map, not the ResourceManager, or models injected by other mods are
 * lost.
 * Priority above ModernFix (1000) so this replaces its loader.
 */
@Mixin(value = BakedModelManager.class, priority = 1100)
public abstract class ModernFixInjectedModelsMixin {

    @ModifyArg(method = "reloadModels", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenCompose(Ljava/util/function/Function;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0), index = 0)
    private static Function<Map<Identifier, Resource>, ? extends CompletionStage<Map<Identifier, JsonUnbakedModel>>> elysiumcore$loadFromResourceMap(
            Function<Map<Identifier, Resource>, ? extends CompletionStage<Map<Identifier, JsonUnbakedModel>>> original) {
        return resourceMap -> {
            Map<Identifier, Resource> snapshot = Map.copyOf(resourceMap);
            LoadingCache<Identifier, JsonUnbakedModel> cache = CacheBuilder.newBuilder()
                    .maximumSize(100)
                    .build(CacheLoader.from(id -> elysiumcore$loadModel(id, snapshot.get(id))));
            return CompletableFuture.completedFuture(Maps.asMap(snapshot.keySet(), cache::getUnchecked));
        };
    }

    private static JsonUnbakedModel elysiumcore$loadModel(Identifier id, Resource resource) {
        try (BufferedReader reader = resource.getReader()) {
            return JsonUnbakedModel.deserialize(reader);
        } catch (Exception e) {
            Logger logger = LoggerFactory.getLogger("elysiumcore");
            logger.error("Couldn't load model {}", id, e);
            return JsonUnbakedModel.deserialize("{}");
        }
    }
}
