package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.fizzware.dramaticdoors.fabric.compat.DDCompatRecipe;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.every_compat.modules.fabric.dramatic_doors.DramaticDoorsModule;
import net.mehvahdjukaar.moonlight.api.set.BlockType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

@Mixin(value = SimpleModule.class, remap = false)
public abstract class DramaticDoorsEveryCompatMixin {

    @WrapOperation(method = "isEntryAlreadyRegistered*", at = @At(value = "INVOKE", target = "Ljava/util/List;contains(Ljava/lang/Object;)Z", ordinal = 0), require = 1, allow = 1, remap = false)
    private boolean elysiumcore$preferNativeDoors(List<?> supportedMods, Object namespace,
            Operation<Boolean> original, String entrySetId, Identifier blockId,
            BlockType blockType, Registry<?> registry) {
        if (!((Object) this instanceof DramaticDoorsModule)
                || !(blockType instanceof WoodType woodType)
                || !(entrySetId.equals("dramaticdoors:short_door")
                        || entrySetId.equals("dramaticdoors:tall_door"))) {
            return original.call(supportedMods, namespace);
        }

        if (!ElysiumCoreCommonConfig.config.compatibility.dramaticDoorsEveryCompatFix) {
            return original.call(supportedMods, namespace);
        }

        Block baseDoor = woodType.getBlockOfThis("door");
        if (baseDoor == null) {
            return original.call(supportedMods, namespace);
        }

        boolean tall = entrySetId.equals("dramaticdoors:tall_door");
        String baseId = Registries.BLOCK.getId(baseDoor).toString();

        List<JsonObject> recipes = tall
                ? DDCompatRecipe.TALL_DOOR_RECIPES
                : DDCompatRecipe.SHORT_DOOR_RECIPES;

        for (JsonObject recipe : recipes) {
            JsonObject ingredient = tall
                    ? recipe.getAsJsonObject("key").getAsJsonObject("#")
                    : recipe.getAsJsonObject("ingredient");

            if (ingredient == null || !ingredient.has("item")
                    || !baseId.equals(ingredient.get("item").getAsString())) {
                continue;
            }

            Identifier nativeDoor = Identifier.tryParse(
                    recipe.getAsJsonObject("result").get("id").getAsString());

            if (nativeDoor != null && nativeDoor.getNamespace().equals("dramaticdoors")
                    && registry.containsId(nativeDoor)) {
                return true;
            }
        }

        return false;
    }
}