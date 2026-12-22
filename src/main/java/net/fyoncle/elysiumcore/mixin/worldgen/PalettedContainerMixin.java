// Ported to Yarn from embeddedt/ModernFix (LGPL-3.0).
package net.fyoncle.elysiumcore.mixin.worldgen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.fyoncle.elysiumcore.worldgen.ExtendedPalettedContainer;
import net.minecraft.world.chunk.Palette;
import net.minecraft.world.chunk.PalettedContainer;

@Mixin(PalettedContainer.class)
public class PalettedContainerMixin<T> implements ExtendedPalettedContainer<T> {
    @Shadow
    private volatile PalettedContainer.Data<T> data;

    @Override
    public Palette<T> elysiumcore$getPalette() {
        return this.data.palette();
    }
}
