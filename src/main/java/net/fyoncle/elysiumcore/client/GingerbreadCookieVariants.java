package net.fyoncle.elysiumcore.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.compatibility.RecipeViewerState;
import net.minecraft.client.item.ClampedModelPredicateProvider;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class GingerbreadCookieVariants {
    private GingerbreadCookieVariants() {
    }

    public static void register() {
        Identifier cookie = Identifier.of("snowyspirit", "gingerbread_cookie");
        if (!FabricLoader.getInstance().isModLoaded("emi") || !Registries.ITEM.containsId(cookie))
            return;

        Item item = Registries.ITEM.get(cookie);
        Identifier shape = Identifier.of("shape");
        if (!(ModelPredicateProviderRegistry.get(item.getDefaultStack(),
                shape) instanceof ClampedModelPredicateProvider original))
            return;

        ModelPredicateProviderRegistry.register(item, shape,
                (stack, world, entity,
                        seed) -> RecipeViewerState.isActive()
                                && ElysiumCoreClientConfig.config.compatibility.snowySpiritCookieRecipeViewerFix
                                        ? 0f
                                        : original.unclampedCall(stack, world, entity, seed));
    }
}