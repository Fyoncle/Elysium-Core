package net.fyoncle.elysiumcore;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.resource.ElysiumCoreDataPackProvider;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class ElysiumCoreCommon implements ModInitializer {
    @Override
    public void onInitialize() {
        ElysiumCoreDataPackProvider.register();
        GlowingFlowers.apply();
        registerPortalWarn();
    }

    private void registerPortalWarn() {
        if (!FabricLoader.getInstance().isModLoaded("dimensional_tears"))
            return;
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!ElysiumCoreConfig.config.compatibility.dimensionalTearsPortalWarning)
                return ActionResult.PASS;
            if (!player.getStackInHand(hand).isOf(Items.FLINT_AND_STEEL))
                return ActionResult.PASS;
            if (!world.getBlockState(hitResult.getBlockPos()).isOf(Blocks.OBSIDIAN))
                return ActionResult.PASS;

            if (!world.isClient) {
                player.sendMessage(Text.translatable("elysiumcore.portal_denied"), true);
            }
            return ActionResult.PASS;
        });
    }
}