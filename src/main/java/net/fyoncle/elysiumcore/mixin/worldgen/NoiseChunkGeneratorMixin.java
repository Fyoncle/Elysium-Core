// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.fyoncle.elysiumcore.worldgen.ExtendedPalettedContainer;
import net.fyoncle.elysiumcore.worldgen.ExtendedSurfaceContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;

@Mixin(NoiseChunkGenerator.class)
public class NoiseChunkGeneratorMixin {
    @SuppressWarnings("unchecked")
    private static void elysiumcore$accumulate(Set<RegistryKey<Biome>> chunkBiomes, ChunkSection section) {
        var palette = ((ExtendedPalettedContainer<RegistryEntry<Biome>>) section.getBiomeContainer())
                .elysiumcore$getPalette();
        if (palette.getSize() == 1) {
            // No need to iterate the storage itself, as there can only be one value
            chunkBiomes.add(palette.get(0).getKey().orElseThrow());
        } else {
            // Use forEachValue() rather than raw palette iteration.
            // PalettedContainer.recreate() seeds the new
            // palette with Biomes.PLAINS (the initial default), leaving a stale palette
            // entry even after
            // fillBiomesFromNoise replaces all cells with real biomes. forEachValue() only
            // visits entries that
            // are actually referenced in the backing storage, so stale entries are
            // correctly excluded.
            section.getBiomeContainer().forEachValue(holder -> chunkBiomes.add(holder.getKey().orElseThrow()));
        }
    }

    private static Set<RegistryKey<Biome>> elysiumcore$obtainBiomes(ChunkRegion region, ChunkPos center,
            int chunkRadius) {
        Set<RegistryKey<Biome>> chunkBiomes = new ReferenceOpenHashSet<>();
        for (int z = center.z - chunkRadius; z <= center.z + chunkRadius; z++) {
            for (int x = center.x - chunkRadius; x <= center.x + chunkRadius; x++) {
                var chunk = region.getChunk(x, z);
                for (var section : chunk.getSectionArray()) {
                    elysiumcore$accumulate(chunkBiomes, section);
                }
            }
        }
        return chunkBiomes;
    }

    /**
     * @author embeddedt
     * @reason scan for all biomes in the chunk and its neighbors before building
     *         surface
     */
    @Inject(method = "buildSurface(Lnet/minecraft/world/ChunkRegion;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/chunk/Chunk;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/chunk/NoiseChunkGenerator;buildSurface(Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/world/gen/HeightContext;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/biome/source/BiomeAccess;Lnet/minecraft/registry/Registry;Lnet/minecraft/world/gen/chunk/Blender;)V"))
    private void elysiumcore$findNearbyBiomes(ChunkRegion level, StructureAccessor structureManager, NoiseConfig random,
            Chunk chunk, CallbackInfo ci) {
        try {
            ExtendedSurfaceContext.COMPUTED_POSSIBLE_BIOMES.set(elysiumcore$obtainBiomes(level, chunk.getPos(), 1));
        } catch (Exception e) {
            // Fall back to vanilla logic of not knowing the biomes in advance
            ExtendedSurfaceContext.COMPUTED_POSSIBLE_BIOMES.remove();
        }
    }
}
