package net.fyoncle.elysiumcore.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.util.math.noise.PerlinNoiseSampler;

@Mixin(PerlinNoiseSampler.class)
public interface PerlinNoiseSamplerInvoker {

    @Invoker("sample")
    double elysiumcore$sampleGrid(int sectionX, int sectionY, int sectionZ,
            double localX, double localY, double localZ, double fadeLocalY);
}