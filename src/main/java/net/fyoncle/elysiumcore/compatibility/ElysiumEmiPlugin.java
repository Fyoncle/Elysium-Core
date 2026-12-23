package net.fyoncle.elysiumcore.compatibility;

import java.util.ArrayList;
import java.util.List;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import net.fyoncle.elysiumcore.ElysiumCoreClient;
import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.item.BrushItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class ElysiumEmiPlugin implements EmiPlugin {

        private static final Identifier TEARS_BOTTLE = Identifier.of("dimensional_tears", "dimensional_tears_bottle");

        @Override
        public void register(EmiRegistry registry) {
                registerComponentRecipe(registry, "exposure", "photograph_aging", "exposure:photograph",
                                "exposure:aged_photograph");
                registerComponentRecipe(registry, "horseman", "copper_horn", "minecraft:goat_horn",
                                "horseman:copper_horn");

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

        private static void registerComponentRecipe(EmiRegistry registry, String namespace, String recipePath,
                        String sourceId, String resultId) {
                Identifier recipeId = Identifier.of(namespace, recipePath);
                Identifier source = Identifier.of(sourceId);
                Identifier result = Identifier.of(resultId);

                if (!Registries.ITEM.containsId(source) || !Registries.ITEM.containsId(result)) {
                        return;
                }

                var entry = registry.getRecipeManager().get(recipeId);
                if (entry.isEmpty()) {
                        return;
                }

                var ingredients = entry.get().value().getIngredients();
                if (ingredients.isEmpty() || ingredients.stream().anyMatch(Ingredient::isEmpty)) {
                        return;
                }

                Item sourceItem = Registries.ITEM.get(source);
                List<EmiIngredient> inputs = new ArrayList<>();

                if (ingredients.stream().noneMatch(ingredient -> ingredient.test(sourceItem.getDefaultStack()))) {
                        inputs.add(EmiStack.of(sourceItem));
                }

                for (Ingredient ingredient : ingredients) {
                        inputs.add(displayIngredient(ingredient));
                }

                registry.addRecipe(new EmiCraftingRecipe(
                                inputs,
                                EmiStack.of(Registries.ITEM.get(result)),
                                Identifier.of(ElysiumCoreClient.MOD_ID, "/crafting/" + namespace + "/" + recipePath),
                                true) {
                        @Override
                        public boolean supportsRecipeTree() {
                                return false;
                        }

                        @Override
                        public boolean hideCraftable() {
                                return true;
                        }
                });
        }

        private static EmiIngredient displayIngredient(Ingredient ingredient) {
                ItemStack[] matchingStacks = ingredient.getMatchingStacks();
                List<EmiStack> brushes = new ArrayList<>();

                for (ItemStack stack : matchingStacks) {
                        if (!(stack.getItem() instanceof BrushItem)) {
                                return EmiIngredient.of(ingredient);
                        }

                        ItemStack remainder = stack.copy();
                        remainder.setDamage(stack.getDamage() + 1);
                        EmiStack display = EmiStack.of(stack.copy());

                        if (remainder.getDamage() < remainder.getMaxDamage()) {
                                display.setRemainder(EmiStack.of(remainder));
                        }
                        brushes.add(display);
                }

                if (brushes.isEmpty()) {
                        return EmiStack.EMPTY;
                }
                return brushes.size() == 1 ? brushes.getFirst() : new ListEmiIngredient(brushes, 1);
        }
}