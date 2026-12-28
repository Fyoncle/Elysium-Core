package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.fyoncle.elysiumcore.mixin.accessor.PerlinNoiseSamplerInvoker;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.InterpolatedNoiseSampler;
import net.minecraft.util.math.noise.PerlinNoiseSampler;

@Mixin(InterpolatedNoiseSampler.class)
public abstract class ClassicFarlandsC2MEPerlinMixin {

    @SuppressWarnings("deprecation")
    @Redirect(method = "sample(Lnet/minecraft/world/gen/densityfunction/DensityFunction$NoisePos;)D", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/noise/PerlinNoiseSampler;sample(DDDDD)D"), require = 3, allow = 3)
    private double elysiumcore$samplePerlin(PerlinNoiseSampler sampler,
            double x, double y, double z, double yScale, double yMax) {

        double d = x + sampler.originX;
        double f = z + sampler.originZ;

        if (d >= -0x1p31 && d < 0x1p31
                && f >= -0x1p31 && f < 0x1p31) {
            return sampler.sample(x, y, z, yScale, yMax);
        }

        double e = y + sampler.originY;

        int sectionX = MathHelper.floor(d);
        int sectionY = MathHelper.floor(e);
        int sectionZ = MathHelper.floor(f);

        double localX = d - sectionX;
        double localY = e - sectionY;
        double localZ = f - sectionZ;

        double offset = 0.0D;

        if (yScale != 0.0D) {
            double limit = yMax >= 0.0D && yMax < localY
                    ? yMax
                    : localY;
            offset = MathHelper.floor(limit / yScale + 1.0E-7F) * yScale;
        }

        return ((PerlinNoiseSamplerInvoker) (Object) sampler)
                .elysiumcore$sampleGrid(sectionX, sectionY, sectionZ,
                        localX, localY - offset, localZ, localY);
    }
}