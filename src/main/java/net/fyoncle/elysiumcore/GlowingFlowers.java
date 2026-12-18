package net.fyoncle.elysiumcore;

import java.util.function.ToIntFunction;

import net.fyoncle.elysiumcore.mixin.accessor.AbstractBlockStateAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchflowerBlock;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class GlowingFlowers {
    private GlowingFlowers() {
    }

    public static void apply() {
        if (!ElysiumCoreConfig.config.cosmetic.doGlowingFlowers)
            return;

        set(Blocks.TORCHFLOWER, s -> 12);
        set(Blocks.POTTED_TORCHFLOWER, s -> 14);
        set(Blocks.TORCHFLOWER_CROP, s -> s.get(TorchflowerBlock.AGE) == 0 ? 3 : 7);

        for (Identifier id : Registries.BLOCK.getIds()) {
            switch (id.getPath()) {
                case "open_eyeblossom" -> set(Registries.BLOCK.get(id), s -> 4);
                case "closed_eyeblossom" -> set(Registries.BLOCK.get(id), s -> 1);
                case "potted_open_eyeblossom" -> set(Registries.BLOCK.get(id), s -> 13);
                case "potted_closed_eyeblossom" -> set(Registries.BLOCK.get(id), s -> 3);
                default -> {
                }
            }
        }
    }

    private static void set(Block block, ToIntFunction<BlockState> level) {
        for (BlockState state : block.getStateManager().getStates()) {
            ((AbstractBlockStateAccessor) state).elysiumcore$setLuminance(level.applyAsInt(state));
        }
    }
}