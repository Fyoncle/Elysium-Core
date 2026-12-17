package net.fyoncle.elysiumcore;

import java.util.List;
import java.util.function.ToIntFunction;

import net.fyoncle.elysiumcore.mixin.accessor.AbstractBlockStateAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchflowerBlock;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class GlowingFlowers {
    private static final List<String> NAMESPACES = List.of("minecraft", "vanillabackport");

    private GlowingFlowers() {
    }

    public static void apply() {
        if (!ElysiumCoreConfig.config.cosmetic.doGlowingFlowers)
            return;
        set(Blocks.TORCHFLOWER, s -> 12);
        set(Blocks.POTTED_TORCHFLOWER, s -> 14);
        set(Blocks.TORCHFLOWER_CROP, s -> switch (s.get(TorchflowerBlock.AGE)) {
            case 0 -> 3;
            case 1 -> 7;
            default -> 0;
        });

        setById("open_eyeblossom", 4);
        setById("closed_eyeblossom", 1);
        setById("potted_open_eyeblossom", 13);
        setById("potted_closed_eyeblossom", 3);
    }

    private static void setById(String path, int level) {
        for (String ns : NAMESPACES) {
            Identifier id = Identifier.of(ns, path);
            if (Registries.BLOCK.containsId(id)) {
                set(Registries.BLOCK.get(id), s -> level);
                return;
            }
        }
    }

    private static void set(Block block, ToIntFunction<BlockState> level) {
        for (BlockState state : block.getStateManager().getStates()) {
            ((AbstractBlockStateAccessor) state).elysiumcore$setLuminance(level.applyAsInt(state));
        }
    }
}