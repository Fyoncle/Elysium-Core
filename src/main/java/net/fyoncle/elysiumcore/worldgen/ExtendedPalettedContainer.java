// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.worldgen;

import net.minecraft.world.chunk.Palette;

public interface ExtendedPalettedContainer<T> {
    Palette<T> elysiumcore$getPalette();
}
