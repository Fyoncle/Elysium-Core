package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.fyoncle.elysiumcore.mixin.accessor.EntryListWidgetAccessor;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.text.Text;

@Mixin(GameOptionsScreen.class)
public abstract class OptionListLayoutMixin extends Screen {

    @Unique
    private static final int ELYSIUMCORE$LIFT = 12;

    @Shadow
    protected OptionListWidget body;

    protected OptionListLayoutMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void elysiumcore$centerAfterInit(CallbackInfo ci) {
        this.elysiumcore$centerList();
    }

    @Inject(method = "initTabNavigation", at = @At("RETURN"), require = 0)
    private void elysiumcore$centerAfterRefresh(CallbackInfo ci) {
        this.elysiumcore$centerList();
    }

    @Unique
    private void elysiumcore$centerList() {
        if (this.body == null)
            return;

        EntryListWidgetAccessor list = (EntryListWidgetAccessor) (Object) this.body;
        list.elysiumcore$setHeaderHeight(0);
        if (!ElysiumCoreConfig.config.cosmetic.doCenteredScreens)
            return;

        int content = list.elysiumcore$getMaxPosition();
        int viewport = this.body.getHeight() - 4;
        if (content >= viewport)
            return;

        int pad = Math.max(0, (viewport - content) / 2 - ELYSIUMCORE$LIFT);
        list.elysiumcore$setHeaderHeight(pad);
        this.body.setScrollAmount(0);
    }
}