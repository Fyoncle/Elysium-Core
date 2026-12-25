package net.fyoncle.elysiumcore.compatibility;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public class IcebergTooltipCanceller implements MixinCanceller {
    private static final Set<String> CANCELLED_MIXINS = Set.of(
            "com.anthonyhilyard.iceberg.mixin.GuiGraphicsMixin",
            "com.anthonyhilyard.iceberg.fabric.mixin.GuiGraphicsMixin",
            "com.anthonyhilyard.iceberg.mixin.ClientTextTooltipMixin",
            "com.anthonyhilyard.iceberg.mixin.TooltipRenderUtilMixin",
            "com.anthonyhilyard.iceberg.fabric.mixin.TooltipRenderUtilMixin",
            "com.anthonyhilyard.iceberg.mixin.ScreenMixin",
            "com.anthonyhilyard.iceberg.mixin.GuiMixin");

    private final boolean enabled = isEnabled();

    private static boolean isEnabled() {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.getEnvironmentType() != EnvType.CLIENT
                || !loader.isModLoaded("iceberg")
                || !loader.isModLoaded("highlighter")
                || loader.isModLoaded("legendarytooltips")
                || loader.isModLoaded("equipmentcompare")) {
            return false;
        }

        Path config = loader.getConfigDir().resolve("elysiumcore/config.toml");
        if (!Files.isRegularFile(config))
            return true;

        try (var lines = Files.lines(config)) {
            return lines.noneMatch(line -> line.split("#", 2)[0].strip()
                    .matches("icebergTooltipIsolation\\s*=\\s*false"));
        } catch (IOException e) {
            return true;
        }
    }

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return enabled && CANCELLED_MIXINS.contains(mixinClassName);
    }
}