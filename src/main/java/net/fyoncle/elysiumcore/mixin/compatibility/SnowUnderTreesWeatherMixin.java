package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.fyoncle.elysiumcore.compatibility.SnowUnderTrees;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import snownee.snow.WorldTickHandler;

@Mixin(value = WorldTickHandler.class, remap = false)
public class SnowUnderTreesWeatherMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private static void elysiumcore$snowBelowCanopy(ServerWorld world, BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {
        if (world.isRaining())
            SnowUnderTrees.place(world, pos, false);
    }
}