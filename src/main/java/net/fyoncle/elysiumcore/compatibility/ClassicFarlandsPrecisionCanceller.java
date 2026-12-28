package net.fyoncle.elysiumcore.compatibility;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import net.fabricmc.loader.api.FabricLoader;

public final class ClassicFarlandsPrecisionCanceller implements MixinCanceller {

    public static final boolean ENABLED = isEnabled();

    private static boolean isEnabled() {
        FabricLoader loader = FabricLoader.getInstance();

        if (!loader.isModLoaded("classicfarlands")) {
            return false;
        }

        Path config = loader.getConfigDir()
                .resolve("elysiumcore/common.toml");

        if (Files.notExists(config)) {
            return true;
        }

        try {
            boolean compatibility = false;

            for (String raw : Files.readAllLines(config)) {
                String line = raw.split("#", 2)[0].strip();

                if (line.startsWith("[") && line.endsWith("]")) {
                    compatibility = line.equals("[compatibility]");
                    continue;
                }

                if (!compatibility) {
                    continue;
                }

                String[] entry = line.split("=", 2);

                if (!entry[0].strip().equals("classicFarlandsC2meFix")) {
                    continue;
                }

                if (entry.length != 2) {
                    throw new IllegalStateException("Invalid classicFarlandsC2meFix");
                }

                return switch (entry[1].strip()) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> throw new IllegalStateException(
                            "Invalid classicFarlandsC2meFix");
                };
            }

            return true;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return ENABLED && mixinClassName.equals(
                "archives.tater.classicfarlands.mixin.OctavePerlinNoiseSamplerMixin");
    }
}