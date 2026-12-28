package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import archives.tater.classicfarlands.ClassicFarlands;
import net.minecraft.util.math.noise.InterpolatedNoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.world.gen.densityfunction.DensityFunction;

@Mixin(InterpolatedNoiseSampler.class)
public abstract class ClassicFarlandsPrecisionMixin {

    @Unique
    private static final String ELYSIUMCORE$SAMPLE = "sample(Lnet/minecraft/world/gen/densityfunction/DensityFunction$NoisePos;)D";

    @Unique
    private static final String ELYSIUMCORE$PRECISION = "Lnet/minecraft/util/math/noise/OctavePerlinNoiseSampler;maintainPrecision(D)D";

    @Unique
    private static double elysiumcore$axisPrecision(double value, int coordinate) {
        return Math.abs((long) coordinate) > ClassicFarlands.COORDINATE_DISTANCE
                ? value
                : OctavePerlinNoiseSampler.maintainPrecision(value);
    }

    @Redirect(method = ELYSIUMCORE$SAMPLE, at = @At(value = "INVOKE", target = ELYSIUMCORE$PRECISION, ordinal = 0), require = 1, allow = 1)
    private double elysiumcore$selectorX(double value, DensityFunction.NoisePos pos) {
        return elysiumcore$axisPrecision(value, pos.blockX());
    }

    @Redirect(method = ELYSIUMCORE$SAMPLE, at = @At(value = "INVOKE", target = ELYSIUMCORE$PRECISION, ordinal = 2), require = 1, allow = 1)
    private double elysiumcore$selectorZ(double value, DensityFunction.NoisePos pos) {
        return elysiumcore$axisPrecision(value, pos.blockZ());
    }

    @Redirect(method = ELYSIUMCORE$SAMPLE, at = @At(value = "INVOKE", target = ELYSIUMCORE$PRECISION, ordinal = 3), require = 1, allow = 1)
    private double elysiumcore$limitX(double value, DensityFunction.NoisePos pos) {
        return elysiumcore$axisPrecision(value, pos.blockX());
    }

    @Redirect(method = ELYSIUMCORE$SAMPLE, at = @At(value = "INVOKE", target = ELYSIUMCORE$PRECISION, ordinal = 5), require = 1, allow = 1)
    private double elysiumcore$limitZ(double value, DensityFunction.NoisePos pos) {
        return elysiumcore$axisPrecision(value, pos.blockZ());
    }
}