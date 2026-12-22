// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.worldgen;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.chunk.BlockColumn;

/**
 * Wraps a BlockColumn and prefetches all block states for a column into an
 * array.
 *
 * <p>
 * Writes bypass {@link Chunk#setBlockState} and go directly to the section,
 * skipping heightmap and light updates that are unnecessary during the surface
 * building
 * stage (which runs before {@code INITIALIZE_LIGHT}).
 */
public class PrefetchingBlockColumn implements BlockColumn {
    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private static final BlockState VOID_AIR = Blocks.VOID_AIR.getDefaultState();

    private final BlockState[] states;
    private final BlockPos.Mutable cursor = new BlockPos.Mutable();

    private Chunk chunk;
    private ChunkSection[] sections;
    private int minBuildHeight;
    private int localX, localZ;

    public PrefetchingBlockColumn(int height) {
        this.states = new BlockState[height];
    }

    public int getExpectedHeight() {
        return this.states.length;
    }

    /**
     * Prefetch all block states for the column at the given local XZ coordinates.
     * Must be called before any getState/setState calls for this column.
     */
    public void prefetch(Chunk chunk, int localX, int localZ) {
        if (chunk.getHeight() != this.states.length) {
            throw new IllegalStateException();
        }
        this.chunk = chunk;
        this.sections = chunk.getSectionArray();
        this.minBuildHeight = chunk.getBottomY();
        this.localX = localX;
        this.localZ = localZ;
        var sections = this.sections;
        var states = this.states;
        int offset = 0;
        for (ChunkSection section : sections) {
            if (section.isEmpty()) {
                for (int y = 0; y < 16; y++) {
                    states[offset + y] = AIR;
                }
            } else {
                var container = section.getBlockStateContainer();
                for (int y = 0; y < 16; y++) {
                    states[offset + y] = container.get(localX, y, localZ);
                }
            }
            offset += 16;
        }
    }

    /**
     * Clear cached references to allow GC of the chunk between uses.
     */
    public void dispose() {
        this.chunk = null;
        this.sections = null;
    }

    @Override
    public BlockState getState(int y) {
        int idx = y - minBuildHeight;
        if (idx >= 0 && idx < states.length) {
            return states[idx];
        }
        return VOID_AIR;
    }

    private void markPostprocessing(int y) {
        cursor.set(
                ChunkSectionPos.getOffsetPos(chunk.getPos().x, localX),
                y,
                ChunkSectionPos.getOffsetPos(chunk.getPos().z, localZ));
        chunk.markBlockForPostProcessing(cursor);
    }

    private void updateHeightmap(Heightmap.Type type, int y, BlockState newState) {
        chunk.getHeightmap(type).trackUpdate(localX, y, localZ, newState);
    }

    @Override
    @SuppressWarnings("deprecation") // vanilla surface building uses blocksMovement too
    public void setState(int y, BlockState state) {
        int idx = y - minBuildHeight;
        var states = this.states;
        if (idx >= 0 && idx < states.length) {
            BlockState oldState = states[idx];
            if (oldState == state) {
                return;
            }
            states[idx] = state;
            // Write directly to the section, bypassing ProtoChunk.setBlockState which
            // does expensive heightmap updates that are not needed during surface building.
            int sectionIdx = idx >> 4;
            sections[sectionIdx].setBlockState(localX, y & 15, localZ, state, false);
            if (!state.getFluidState().isEmpty()) {
                markPostprocessing(y);
            }
            // Update heightmaps if the air/motion-blocking properties changed.
            if (oldState.isAir() != state.isAir()) {
                updateHeightmap(Heightmap.Type.WORLD_SURFACE_WG, y, state);
            }
            if (oldState.blocksMovement() != state.blocksMovement()) {
                updateHeightmap(Heightmap.Type.OCEAN_FLOOR_WG, y, state);
            }
        }
    }
}
