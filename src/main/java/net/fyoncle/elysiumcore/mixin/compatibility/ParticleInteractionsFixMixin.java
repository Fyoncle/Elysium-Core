package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.concurrent.ThreadLocalRandom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.particle.Particle;

// Fixing https://github.com/Enchanted-Games/block-place-particles/issues/72
@Mixin(Particle.class)
public abstract class ParticleInteractionsFixMixin {
    @Shadow
    protected double y;
    @Shadow
    protected boolean collidesWithWorld;
    @Shadow
    private boolean stopped;
    @Unique
    private boolean elysiumcore$hasLanded;

    @Inject(at = @At("TAIL"), method = "tick()V")
    private void elysiumcore$adjustYWhenLanded(CallbackInfo ci) {
        if (!ElysiumCoreClientConfig.config.compatibility.particleInteractionsZFightFix)
            return;
        if (this.collidesWithWorld && this.stopped && !this.elysiumcore$hasLanded) {
            this.elysiumcore$hasLanded = true;
            this.y += ThreadLocalRandom.current().nextDouble(0.0001, 0.0003);
        }
    }
}