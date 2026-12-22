// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.biome.source.BiomeAccess;

@Mixin(BiomeAccess.class)
public interface BiomeAccessAccessor {
    @Accessor("seed")
    long elysiumcore$getZoomSeed();

    @Accessor("storage")
    BiomeAccess.Storage elysiumcore$getBiomeSource();
}
