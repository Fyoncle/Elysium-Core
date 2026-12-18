package net.fyoncle.elysiumcore.client;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.RecipeViewerState;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class GingerbreadCookieVariants {
    private GingerbreadCookieVariants() {
    }

    public static void register() {
        Identifier cookie = Identifier.of("snowyspirit", "gingerbread_cookie");
        if (!ElysiumCoreConfig.config.compatibility.snowySpiritCookieRecipeViewerFix
                || !Registries.ITEM.containsId(cookie)) {
            return;
        }
        ModelPredicateProviderRegistry.register(Registries.ITEM.get(cookie), Identifier.of("shape"),
                (stack, world, entity, seed) -> RecipeViewerState.active ? 0f
                        : Math.floorMod(System.identityHashCode(stack), 4) / 3f);
    }
}