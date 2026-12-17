package net.fyoncle.elysiumcore.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.widget.EntryListWidget;

@Mixin(EntryListWidget.class)
public interface EntryListWidgetAccessor {

    @Accessor("headerHeight")
    void elysiumcore$setHeaderHeight(int headerHeight);

    @Invoker("getMaxPosition")
    int elysiumcore$getMaxPosition();
}