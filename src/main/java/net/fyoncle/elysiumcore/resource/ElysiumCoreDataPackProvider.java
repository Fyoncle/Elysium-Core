package net.fyoncle.elysiumcore.resource;

import static net.fyoncle.elysiumcore.ElysiumCoreClient.MOD_ID;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ElysiumCoreDataPackProvider {
    public static final Identifier PACK_ID = Identifier.of(MOD_ID, "elysiumcore_datapack");

    private ElysiumCoreDataPackProvider() {
    }

    public static void register() {
        if (!ElysiumCoreConfig.config.registerElysiumCoreDataPack)
            return;

        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> ResourceManagerHelper
                .registerBuiltinResourcePack(
                        PACK_ID,
                        container,
                        Text.literal("§fElysium §5Core"),
                        ResourcePackActivationType.ALWAYS_ENABLED));
    }
}