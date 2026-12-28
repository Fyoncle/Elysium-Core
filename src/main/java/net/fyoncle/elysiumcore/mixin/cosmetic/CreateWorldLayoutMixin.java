package net.fyoncle.elysiumcore.mixin.cosmetic;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.custommenus.CreateWorldLayout;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.tab.Tab;
import net.minecraft.client.gui.tab.TabManager;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.text.Text;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldLayoutMixin extends Screen {

    @Shadow
    @Final
    private TabManager tabManager;
    @Shadow
    @Final
    private ThreePartsLayoutWidget layout;

    @Unique
    private final CreateWorldLayout elysiumcore$layout = new CreateWorldLayout();

    protected CreateWorldLayoutMixin(Text title) {
        super(title);
    }

    @WrapOperation(method = "init", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/TabNavigationWidget$Builder;tabs([Lnet/minecraft/client/gui/tab/Tab;)Lnet/minecraft/client/gui/widget/TabNavigationWidget$Builder;"))
    private TabNavigationWidget.Builder elysiumcore$prepareTabs(TabNavigationWidget.Builder builder, Tab[] tabs,
            Operation<TabNavigationWidget.Builder> original) {
        Tab[] prepared = elysiumcore$layout.prepare(tabs, this::addDrawableChild, width, height,
                ElysiumCoreClientConfig.config.cosmetic.doCustomCreateWorldLayout);
        return original.call(builder, prepared);
    }

    @Inject(method = "initTabNavigation", at = @At("RETURN"))
    private void elysiumcore$invalidateLayout(CallbackInfo ci) {
        elysiumcore$layout.invalidate();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$layoutTab(CallbackInfo ci) {
        elysiumcore$layout.update(tabManager.getCurrentTab(), children(), width, layout.getHeaderHeight(),
                height - layout.getFooterHeight(), ElysiumCoreClientConfig.config.cosmetic.doCenteredScreens);
    }
}