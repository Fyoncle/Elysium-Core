// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import java.util.function.Function;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.fyoncle.elysiumcore.worldgen.ChunkBiomeLookup;
import net.fyoncle.elysiumcore.worldgen.ExtendedSurfaceContext;
import net.fyoncle.elysiumcore.worldgen.PrefetchingBlockColumn;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.chunk.BlockColumn;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;
import net.minecraft.world.gen.surfacebuilder.SurfaceBuilder;

@Mixin(value = SurfaceBuilder.class, priority = 2000)
public class SurfaceBuilderMixin {
    private static final ThreadLocal<ChunkBiomeLookup> ELYSIUM_LOOKUP_CACHE = ThreadLocal
            .withInitial(ChunkBiomeLookup::new);
    private static final ThreadLocal<PrefetchingBlockColumn> ELYSIUM_BLOCK_COLUMN = new ThreadLocal<>();

    @ModifyArg(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/surfacebuilder/MaterialRules$MaterialRuleContext;<init>(Lnet/minecraft/world/gen/surfacebuilder/SurfaceBuilder;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/world/gen/chunk/ChunkNoiseSampler;Ljava/util/function/Function;Lnet/minecraft/registry/Registry;Lnet/minecraft/world/gen/HeightContext;)V"), index = 4)
    private Function<BlockPos, RegistryEntry<Biome>> useFasterLookup(
            Function<BlockPos, RegistryEntry<Biome>> biomeGetter,
            @Local(ordinal = 0, argsOnly = true) BiomeAccess manager,
            @Local(ordinal = 0, argsOnly = true) Chunk chunk,
            @Share("chunkBiomeLookup") LocalRef<ChunkBiomeLookup> lookupRef) {
        // If mods use their own BiomeAccess subclass, we cannot trust them to use the
        // same blurring as vanilla,
        // so we cannot apply our optimized path
        if (manager.getClass() == BiomeAccess.class) {
            var lookup = ELYSIUM_LOOKUP_CACHE.get();
            BiomeAccessAccessor accessor = (BiomeAccessAccessor) manager;
            lookup.prepare(accessor.elysiumcore$getBiomeSource(), accessor.elysiumcore$getZoomSeed(), chunk, manager);
            lookupRef.set(lookup);
            return lookup;
        } else {
            lookupRef.set(null);
            return biomeGetter;
        }
    }

    @Inject(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/surfacebuilder/MaterialRules$MaterialRule;apply(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0))
    private void injectBiomesOnContext(CallbackInfo ci,
            @Local(ordinal = 0) MaterialRules.MaterialRuleContext surfacerules$context) {
        ((ExtendedSurfaceContext) (Object) surfacerules$context).elysiumcore$applyPossibleBiomes();
    }

    @Inject(method = "buildSurface", at = @At("TAIL"))
    private void finishAndDisposeLookups(NoiseConfig randomState, BiomeAccess biomeManager, Registry<Biome> biomes,
            boolean p_224652_, HeightContext context, Chunk chunk, ChunkNoiseSampler noiseChunk,
            MaterialRules.MaterialRule ruleSource, CallbackInfo ci) {
        ELYSIUM_LOOKUP_CACHE.get().dispose();
        var column = ELYSIUM_BLOCK_COLUMN.get();
        if (column != null) {
            column.dispose();
        }
    }

    @Redirect(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/source/BiomeAccess;getBiome(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/registry/entry/RegistryEntry;"))
    private RegistryEntry<Biome> useFasterLookup(BiomeAccess instance, BlockPos pos,
            @Share("chunkBiomeLookup") LocalRef<ChunkBiomeLookup> lookupRef) {
        var lookup = lookupRef.get();
        if (lookup != null) {
            return lookup.apply(pos);
        } else {
            return instance.getBiome(pos);
        }
    }

    @Inject(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/surfacebuilder/MaterialRules$MaterialRuleContext;<init>(Lnet/minecraft/world/gen/surfacebuilder/SurfaceBuilder;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/world/gen/chunk/ChunkNoiseSampler;Ljava/util/function/Function;Lnet/minecraft/registry/Registry;Lnet/minecraft/world/gen/HeightContext;)V"))
    private void captureRealBlockColumn(CallbackInfo ci, @Local(ordinal = 0) LocalRef<BlockColumn> column,
            @Local(ordinal = 0, argsOnly = true) Chunk chunk,
            @Share("prefetchColumn") LocalRef<PrefetchingBlockColumn> prefetchRef) {
        var prefetchingBlockColumn = ELYSIUM_BLOCK_COLUMN.get();
        if (prefetchingBlockColumn == null || prefetchingBlockColumn.getExpectedHeight() != chunk.getHeight()) {
            prefetchingBlockColumn = new PrefetchingBlockColumn(chunk.getHeight());
            ELYSIUM_BLOCK_COLUMN.set(prefetchingBlockColumn);
        }
        column.set(prefetchingBlockColumn);
        prefetchRef.set(prefetchingBlockColumn);
    }

    @Inject(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos$Mutable;setZ(I)Lnet/minecraft/util/math/BlockPos$Mutable;", ordinal = 0, shift = At.Shift.AFTER))
    private void prefetchBlockArray(NoiseConfig randomState, BiomeAccess biomeManager, Registry<Biome> biomes,
            boolean p_224652_,
            HeightContext context, Chunk chunk, ChunkNoiseSampler noiseChunk, MaterialRules.MaterialRule ruleSource,
            CallbackInfo ci,
            @Local(ordinal = 0) BlockColumn column,
            @Local(ordinal = 0) BlockPos.Mutable cursor) {
        ((PrefetchingBlockColumn) column).prefetch(chunk, cursor.getX() & 15, cursor.getZ() & 15);
    }
}
