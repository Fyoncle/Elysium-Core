// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.worldgen;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;

public interface ExtendedSurfaceContext {
    ThreadLocal<Set<RegistryKey<Biome>>> COMPUTED_POSSIBLE_BIOMES = new ThreadLocal<>();

    @Nullable
    Set<RegistryKey<Biome>> elysiumcore$getPossibleBiomes();

    void elysiumcore$applyPossibleBiomes();
}
