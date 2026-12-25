package net.fyoncle.elysiumcore.compatibility;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SnowBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldAccess;
import snownee.snow.Hooks;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.SnowVariant;
import snownee.snow.util.CommonProxy;

public final class SnowUnderTrees {
    private SnowUnderTrees() {
    }

    public static void place(WorldAccess world, BlockPos column, boolean worldgen) {
        if (!ElysiumCoreCommonConfig.config.compatibility.snowUnderTrees
                || SnowCommonConfig.restoreOriginalBlocks
                || (worldgen && !SnowCommonConfig.replaceWorldFeature)
                || (!worldgen && SnowCommonConfig.snowAccumulationMaxLayers <= 0))
            return;

        BlockPos.Mutable canopy = world.getTopPosition(
                Heightmap.Type.MOTION_BLOCKING, column).down().mutableCopy();

        while (canopy.getY() >= world.getBottomY()
                && world.getBlockState(canopy).getBlock() instanceof SnowBlock) {
            canopy.move(Direction.DOWN);
        }

        if (canopy.getY() < world.getBottomY()
                || !world.getBlockState(canopy).isIn(BlockTags.LEAVES))
            return;

        BlockPos.Mutable floor = world.getTopPosition(
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column).down().mutableCopy();
        floor.setY(Math.min(floor.getY(), canopy.getY() - 1));

        while (floor.getY() >= world.getBottomY()) {
            BlockState state = world.getBlockState(floor);
            if (!state.isAir() && !state.isIn(BlockTags.LEAVES) && !state.isIn(BlockTags.LOGS))
                break;
            floor.move(Direction.DOWN);
        }

        if (floor.getY() < world.getBottomY())
            return;

        BlockState floorState = world.getBlockState(floor);
        if (floorState.getBlock() instanceof SnowVariant)
            return;

        BlockPos pos = floor.up();
        if (!floorState.isSideSolidFullSquare(world, floor, Direction.UP)
                && Hooks.canContainState(floorState)) {
            pos = floor.toImmutable();
        }

        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof SnowVariant || !state.getFluidState().isEmpty())
            return;

        var biome = world.getBiome(pos);
        if (!biome.value().hasPrecipitation()
                || (worldgen && biome.value().getTemperature() >= 0.15F)
                || !CommonProxy.coldEnoughToSnow(world, pos, biome)
                || world.getLightLevel(LightType.BLOCK, pos) > SnowCommonConfig.snowSpawnMaxLightLevel)
            return;

        BlockPos below = pos.down();
        if (!world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP))
            return;

        int flags = worldgen ? Block.NOTIFY_LISTENERS : Block.NOTIFY_ALL;
        if (Hooks.convert(world, pos, state, 1, flags, SnowCommonConfig.placeSnowOnBlockNaturally)) {
            BlockState belowState = world.getBlockState(below);
            if (belowState.contains(Properties.SNOWY))
                world.setBlockState(below, belowState.with(Properties.SNOWY, true), flags);
        }
    }
}