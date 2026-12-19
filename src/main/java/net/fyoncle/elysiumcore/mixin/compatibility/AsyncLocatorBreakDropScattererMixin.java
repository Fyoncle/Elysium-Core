package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.fyoncle.elysiumcore.compatibility.ContainerBreakState;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.ItemScatterer;
import net.minecraft.world.World;

// Fixing https://github.com/alvaro842/AsyncLocator-Refined/issues/13
@Mixin(ItemScatterer.class)
public abstract class AsyncLocatorBreakDropScattererMixin {

    @WrapMethod(method = "spawn(Lnet/minecraft/world/World;DDDLnet/minecraft/inventory/Inventory;)V")
    private static void elysiumcore$flagBreakDrop(World world, double x, double y, double z, Inventory inventory,
            Operation<Void> original) {
        ContainerBreakState.run(() -> original.call(world, x, y, z, inventory));
    }
}
