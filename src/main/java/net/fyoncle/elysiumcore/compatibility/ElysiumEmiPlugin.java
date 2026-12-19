package net.fyoncle.elysiumcore.compatibility;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.fyoncle.elysiumcore.ElysiumCoreClient;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class ElysiumEmiPlugin implements EmiPlugin {

        private static final Identifier TEARS_BOTTLE = Identifier.of("dimensional_tears", "dimensional_tears_bottle");

        @Override
        public void register(EmiRegistry registry) {
                if (!ElysiumCoreConfig.config.compatibility.dimensionalTearsEmiRecipes
                                || !Registries.ITEM.containsId(TEARS_BOTTLE)) {
                        return;
                }

                Item tearsItem = Registries.ITEM.get(TEARS_BOTTLE);
                EmiStack result = EmiStack.of(tearsItem);
                EmiStack bottle = EmiStack.of(Items.GLASS_BOTTLE);

                EmiStack cryingObsidian = EmiStack.of(Items.CRYING_OBSIDIAN);
                registry.addRecipe(EmiWorldInteractionRecipe.builder()
                                .id(Identifier.of(ElysiumCoreClient.MOD_ID, "/world/tears_bottle_crying_obsidian"))
                                .leftInput(cryingObsidian.copy().setRemainder(EmiStack.of(Items.OBSIDIAN)),
                                                slot -> slot.appendTooltip(
                                                                Text.translatable("elysiumcore.emi.becomes_obsidian")
                                                                                .formatted(Formatting.YELLOW)))
                                .rightInput(bottle, false)
                                .output(result)
                                .supportsRecipeTree(false)
                                .build());

                EmiStack anchor = EmiStack.of(Items.RESPAWN_ANCHOR);
                registry.addRecipe(EmiWorldInteractionRecipe.builder()
                                .id(Identifier.of(ElysiumCoreClient.MOD_ID, "/world/tears_bottle_respawn_anchor"))
                                .leftInput(anchor.copy().setRemainder(anchor), slot -> slot.appendTooltip(
                                                Text.translatable("elysiumcore.emi.anchor_charge")
                                                                .formatted(Formatting.YELLOW)))
                                .rightInput(bottle, false)
                                .output(result)
                                .supportsRecipeTree(false)
                                .build());
        }
}