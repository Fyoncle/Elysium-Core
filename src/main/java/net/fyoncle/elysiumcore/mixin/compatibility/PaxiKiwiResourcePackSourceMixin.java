package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.Optional;
import java.util.Set;

import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.yungnickyoung.minecraft.paxi.client.ClientMixinUtil;

import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProvider;

@Mixin(value = ResourcePackManager.class, priority = 2100)
public abstract class PaxiKiwiResourcePackSourceMixin {

    @Shadow
    @Final
    private Set<ResourcePackProvider> providers;

    @Dynamic("Added by Paxi")
    @Inject(method = "getPaxiRepositorySource()Ljava/util/Optional;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void elysiumcore$preferClientPackSource(CallbackInfoReturnable<Optional<ResourcePackProvider>> cir) {
        Optional<ResourcePackProvider> clientSource = ClientMixinUtil.getClientRepositorySource(this.providers);

        if (clientSource.isPresent()) {
            cir.setReturnValue(clientSource);
        }
    }
}