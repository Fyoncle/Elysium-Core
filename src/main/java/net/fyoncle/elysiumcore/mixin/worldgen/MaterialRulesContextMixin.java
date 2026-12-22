// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import net.fyoncle.elysiumcore.worldgen.ExtendedSurfaceContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;

@Mixin(MaterialRules.MaterialRuleContext.class)
public class MaterialRulesContextMixin implements ExtendedSurfaceContext {
    @Nullable
    Set<RegistryKey<Biome>> elysiumcore$possibleBiomes;

    @Override
    public void elysiumcore$applyPossibleBiomes() {
        // Copy into a field so we don't hit a thread local for each
        // BiomeConditionSource instance
        this.elysiumcore$possibleBiomes = ExtendedSurfaceContext.COMPUTED_POSSIBLE_BIOMES.get();
        ExtendedSurfaceContext.COMPUTED_POSSIBLE_BIOMES.remove();
    }

    @Override
    public @Nullable Set<RegistryKey<Biome>> elysiumcore$getPossibleBiomes() {
        return this.elysiumcore$possibleBiomes;
    }
}
