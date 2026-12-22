// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.worldgen.ExtendedSurfaceContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;

@Mixin(MaterialRules.BiomeMaterialCondition.class)
public class BiomeConditionSourceMixin {
    @Shadow
    @Final
    public List<RegistryKey<Biome>> biomes;

    /**
     * @author Mojang, embeddedt
     * @reason Hoist evaluation of the biome conditions where possible, in cases
     *         where we know the chunk contains
     *         no matching biomes, or only matching biomes
     */
    @Inject(method = "apply(Lnet/minecraft/world/gen/surfacebuilder/MaterialRules$MaterialRuleContext;)Lnet/minecraft/world/gen/surfacebuilder/MaterialRules$BooleanSupplier;", at = @At("HEAD"), cancellable = true)
    private void elysiumcore$optimizeCondition(MaterialRules.MaterialRuleContext p_context,
            CallbackInfoReturnable<MaterialRules.BooleanSupplier> cir) {
        var possibleBiomes = ((ExtendedSurfaceContext) (Object) p_context).elysiumcore$getPossibleBiomes();
        if (possibleBiomes != null) {
            if (elysiumcore$guaranteedNoMatch(possibleBiomes)) {
                cir.setReturnValue(() -> false);
            } else if (elysiumcore$alwaysMatches(possibleBiomes)) {
                cir.setReturnValue(() -> true);
            }
        }
    }

    private boolean elysiumcore$guaranteedNoMatch(Set<RegistryKey<Biome>> possibleBiomesInChunk) {
        var testBiomes = this.biomes;
        // noinspection ForLoopReplaceableByForEach
        for (int i = 0; i < testBiomes.size(); i++) {
            if (possibleBiomesInChunk.contains(testBiomes.get(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean elysiumcore$alwaysMatches(Set<RegistryKey<Biome>> possibleBiomesInChunk) {
        var testBiomes = this.biomes;
        // Check each of the biomes in the chunk and see if we'd always match it
        for (var biome : possibleBiomesInChunk) {
            if (!testBiomes.contains(biome)) {
                // at least one biome would not match
                return false;
            }
        }
        return true;
    }
}
