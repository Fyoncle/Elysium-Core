package net.fyoncle.elysiumcore.compatibility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.api.widget.GeneratedSlotWidget;
import dev.emi.emi.api.widget.SlotWidget;
import net.fyoncle.elysiumcore.ElysiumCoreClient;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.block.entity.BannerPatterns;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BrushItem;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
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
                registerDecoratedCuttingBoardRecipe(registry);
                registerBundleColoringRecipes(registry);
                registerBundleWashingRecipe(registry);

                if (!ElysiumCoreClientConfig.config.compatibility.dimensionalTearsEmiRecipes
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

        private static void registerBundleColoringRecipes(EmiRegistry registry) {
                if (!ElysiumCoreClientConfig.config.compatibility.vanillaBackportBundleEmiRecipes) {
                        return;
                }

                var world = MinecraftClient.getInstance().world;
                var entry = registry.getRecipeManager().get(Identifier.ofVanilla("bundle_coloring"));

                if (world == null || entry.isEmpty()
                                || !(entry.get().value() instanceof CraftingRecipe recipe)
                                || !Identifier.ofVanilla("crafting_special_bundlecoloring")
                                                .equals(Registries.RECIPE_SERIALIZER.getId(recipe.getSerializer()))) {
                        return;
                }

                TagKey<Item> bundleTag = TagKey.of(RegistryKeys.ITEM, Identifier.ofVanilla("bundles"));
                List<ItemStack> bundles = Arrays.stream(Ingredient.fromTag(bundleTag).getMatchingStacks())
                                .filter(stack -> !registry.isStackDisabled(EmiStack.of(stack)))
                                .toList();

                for (DyeColor color : DyeColor.values()) {
                        List<ItemStack> dyes = Registries.ITEM.stream()
                                        .filter(item -> item instanceof DyeItem dye && dye.getColor() == color)
                                        .map(ItemStack::new)
                                        .filter(stack -> !registry.isStackDisabled(EmiStack.of(stack)))
                                        .toList();

                        if (dyes.isEmpty()) {
                                continue;
                        }

                        List<EmiStack> inputs = new ArrayList<>();
                        ItemStack result = ItemStack.EMPTY;

                        for (ItemStack bundle : bundles) {
                                CraftingRecipeInput input = CraftingRecipeInput.create(2, 1,
                                                List.of(bundle.copy(), dyes.getFirst().copy()));

                                if (!recipe.matches(input, world)) {
                                        continue;
                                }

                                ItemStack output = recipe.craft(input, world.getRegistryManager());
                                if (output.isEmpty() || output.getItem() == bundle.getItem()
                                                || registry.isStackDisabled(EmiStack.of(output))) {
                                        continue;
                                }

                                inputs.add(EmiStack.of(bundle));
                                result = output;
                        }

                        if (inputs.isEmpty()) {
                                continue;
                        }

                        registry.addRecipe(new EmiCraftingRecipe(
                                        List.of(
                                                        EmiIngredient.of(inputs),
                                                        EmiIngredient.of(dyes.stream().map(EmiStack::of).toList())),
                                        EmiStack.of(result),
                                        Identifier.of(ElysiumCoreClient.MOD_ID,
                                                        "/crafting/vanillabackport/bundle_coloring/" + color.getName()),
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
        }

        private static void registerBundleWashingRecipe(EmiRegistry registry) {
                if (!ElysiumCoreClientConfig.config.compatibility.vanillaBackportBundleEmiRecipes) {
                        return;
                }

                var world = MinecraftClient.getInstance().world;
                var entry = registry.getRecipeManager().get(Identifier.of("supplementaries", "soap/clear"));
                Identifier soapId = Identifier.of("supplementaries", "soap");

                if (world == null || entry.isEmpty()
                                || !(entry.get().value() instanceof CraftingRecipe recipe)
                                || !Registries.ITEM.containsId(soapId)) {
                        return;
                }

                ItemStack soap = Registries.ITEM.get(soapId).getDefaultStack();
                if (registry.isStackDisabled(EmiStack.of(soap))
                                || registry.isStackDisabled(EmiStack.of(Items.BUNDLE))) {
                        return;
                }

                TagKey<Item> bundleTag = TagKey.of(RegistryKeys.ITEM, Identifier.ofVanilla("bundles"));
                List<EmiStack> inputs = new ArrayList<>();

                for (ItemStack bundle : Ingredient.fromTag(bundleTag).getMatchingStacks()) {
                        if (bundle.isOf(Items.BUNDLE) || registry.isStackDisabled(EmiStack.of(bundle))) {
                                continue;
                        }

                        CraftingRecipeInput input = CraftingRecipeInput.create(2, 1,
                                        List.of(bundle.copy(), soap.copy()));

                        if (recipe.matches(input, world)
                                        && recipe.craft(input, world.getRegistryManager()).isOf(Items.BUNDLE)) {
                                inputs.add(EmiStack.of(bundle));
                        }
                }

                if (inputs.isEmpty()) {
                        return;
                }

                registry.addRecipe(new EmiCraftingRecipe(
                                List.of(EmiIngredient.of(inputs), EmiStack.of(soap)),
                                EmiStack.of(Items.BUNDLE),
                                Identifier.of(ElysiumCoreClient.MOD_ID, "/crafting/supplementaries/bundle_washing"),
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

        private record BoardPreview(EmiStack board, EmiStack banner, EmiStack result) {
        }

        private static void registerDecoratedCuttingBoardRecipe(EmiRegistry registry) {
                if (!ElysiumCoreClientConfig.config.compatibility.choppersDelightEmiRecipes) {
                        return;
                }

                var entry = registry.getRecipeManager().get(
                                Identifier.of("choppersdelight", "add_cutting_board_pattern"));
                var world = MinecraftClient.getInstance().world;

                if (world == null || entry.isEmpty()
                                || !(entry.get().value() instanceof CraftingRecipe recipe)) {
                        return;
                }

                TagKey<Item> boardTag = TagKey.of(RegistryKeys.ITEM,
                                Identifier.of("choppersdelight", "cutting_boards"));
                Identifier decoratedId = Identifier.of("choppersdelight", "decorated_cutting_board");

                List<ItemStack> boards = Arrays.stream(Ingredient.fromTag(boardTag).getMatchingStacks())
                                .filter(stack -> !Registries.ITEM.getId(stack.getItem()).equals(decoratedId))
                                .filter(stack -> !registry.isStackDisabled(EmiStack.of(stack)))
                                .toList();

                List<ItemStack> banners = Registries.ITEM.stream()
                                .filter(item -> item instanceof BannerItem)
                                .map(ItemStack::new)
                                .filter(stack -> !registry.isStackDisabled(EmiStack.of(stack)))
                                .toList();

                if (boards.isEmpty() || banners.isEmpty()) {
                        return;
                }

                var registries = world.getRegistryManager();
                var pattern = registries.get(RegistryKeys.BANNER_PATTERN).getEntry(BannerPatterns.CROSS);
                List<BoardPreview> previews = new ArrayList<>();

                for (int i = 0; i < Math.max(boards.size(), banners.size()); i++) {
                        ItemStack board = boards.get(i % boards.size()).copy();
                        ItemStack banner = banners.get(i % banners.size()).copy();

                        DyeColor color = ((BannerItem) banner.getItem()).getColor() == DyeColor.WHITE
                                        ? DyeColor.BLACK
                                        : DyeColor.WHITE;
                        pattern.ifPresent(p -> banner.set(DataComponentTypes.BANNER_PATTERNS,
                                        new BannerPatternsComponent.Builder().add(p, color).build()));

                        CraftingRecipeInput input = CraftingRecipeInput.create(2, 1,
                                        List.of(board, banner));

                        if (!recipe.matches(input, world)) {
                                continue;
                        }

                        ItemStack output = recipe.craft(input, registries);
                        if (!output.isEmpty()) {
                                previews.add(new BoardPreview(EmiStack.of(board), EmiStack.of(banner),
                                                EmiStack.of(output)));
                        }
                }

                if (previews.isEmpty()) {
                        return;
                }

                registry.addRecipe(new EmiPatternCraftingRecipe(
                                List.of(
                                                EmiIngredient.of(boards.stream().map(EmiStack::of).toList()),
                                                EmiIngredient.of(banners.stream().map(EmiStack::of).toList())),
                                previews.getFirst().result(),
                                Identifier.of(ElysiumCoreClient.MOD_ID,
                                                "/crafting/choppersdelight/decorated_cutting_board"),
                                true) {
                        @Override
                        public SlotWidget getInputWidget(int slot, int x, int y) {
                                return switch (slot) {
                                        case 0 -> new GeneratedSlotWidget(
                                                        random -> previews.get(random.nextInt(previews.size())).board(),
                                                        unique, x, y);
                                        case 1 -> new GeneratedSlotWidget(random -> previews
                                                        .get(random.nextInt(previews.size())).banner(), unique, x, y);
                                        default -> new SlotWidget(EmiStack.EMPTY, x, y);
                                };
                        }

                        @Override
                        public SlotWidget getOutputWidget(int x, int y) {
                                return new GeneratedSlotWidget(
                                                random -> previews.get(random.nextInt(previews.size())).result(),
                                                unique, x, y);
                        }

                        @Override
                        public boolean hideCraftable() {
                                return true;
                        }
                });
        }
}