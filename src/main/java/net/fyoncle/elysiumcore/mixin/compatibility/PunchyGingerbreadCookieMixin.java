package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

@Mixin(ItemRenderer.class)
public abstract class PunchyGingerbreadCookieMixin {
    @Unique
    private static final Identifier ELYSIUMCORE$COOKIE = Identifier.of("snowyspirit", "gingerbread_cookie");

    @WrapOperation(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/world/World;III)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/ItemRenderer;getModel(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)Lnet/minecraft/client/render/model/BakedModel;"))
    private BakedModel elysiumcore$stableCookieModel(
            ItemRenderer renderer, ItemStack stack, World world,
            LivingEntity entity, int seed, Operation<BakedModel> original,
            @Local(argsOnly = true) boolean leftHanded,
            @Local(argsOnly = true) ModelTransformationMode mode) {
        if (entity != null
                && ElysiumCoreClientConfig.config.compatibility.snowySpiritCookiePunchyFix
                && ELYSIUMCORE$COOKIE.equals(Registries.ITEM.getId(stack.getItem()))
                && (mode.isFirstPerson()
                        || mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND
                        || mode == ModelTransformationMode.THIRD_PERSON_RIGHT_HAND)) {
            boolean mainHand = (entity.getMainArm() == Arm.LEFT) == leftHanded;
            ItemStack held = mainHand ? entity.getMainHandStack() : entity.getOffHandStack();

            if (ItemStack.areItemsAndComponentsEqual(stack, held)) {
                return original.call(renderer, held, world, entity, seed);
            }
        }
        return original.call(renderer, stack, world, entity, seed);
    }
}