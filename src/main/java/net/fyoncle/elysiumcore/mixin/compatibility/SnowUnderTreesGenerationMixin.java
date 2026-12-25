package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.compatibility.SnowUnderTrees;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.FreezeTopLayerFeature;

@Mixin(FreezeTopLayerFeature.class)
public class SnowUnderTreesGenerationMixin {
    @WrapOperation(method = "generate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/Biome;canSetSnow(Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;)Z"))
    private boolean elysiumcore$snowBelowCanopy(Biome biome, WorldView world, BlockPos pos,
            Operation<Boolean> original) {
        if (world instanceof WorldAccess access)
            SnowUnderTrees.place(access, pos, true);

        return original.call(biome, world, pos);
    }
}