package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.utility.ScreenCentering;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.CreditsAndAttributionScreen;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.text.Text;

@Mixin(CreditsAndAttributionScreen.class)
public abstract class CreditsLayoutMixin extends Screen {

    @Shadow
    @Final
    private ThreePartsLayoutWidget layout;

    @Unique
    private final ScreenCentering.State elysiumcore$state = new ScreenCentering.State();

    protected CreditsLayoutMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void elysiumcore$centerAfterInit(CallbackInfo ci) {
        ScreenCentering.center(this, this.layout, this.elysiumcore$state);
    }

    @Inject(method = "initTabNavigation", at = @At("RETURN"), require = 0)
    private void elysiumcore$centerAfterRefresh(CallbackInfo ci) {
        ScreenCentering.center(this, this.layout, this.elysiumcore$state);
    }
}