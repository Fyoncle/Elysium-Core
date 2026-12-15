package net.fyoncle.elysiumcore.mixin.cosmetic;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.fyoncle.elysiumcore.ElysiumCoreConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.tab.Tab;
import net.minecraft.client.gui.tab.TabManager;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldLayoutMixin extends Screen {

    @Unique
    private static final int ELYSIUMCORE$BUTTON_WIDTH = 150;
    @Unique
    private static final int ELYSIUMCORE$GAP = 8;

    @Shadow
    @Final
    private TabManager tabManager;

    @Unique
    private ClickableWidget elysiumcore$gameRules;
    @Unique
    private ClickableWidget elysiumcore$dataPacks;

    protected CreateWorldLayoutMixin(Text title) {
        super(title);
    }

    @WrapOperation(method = "init", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/TabNavigationWidget$Builder;tabs([Lnet/minecraft/client/gui/tab/Tab;)Lnet/minecraft/client/gui/widget/TabNavigationWidget$Builder;"))
    private TabNavigationWidget.Builder elysiumcore$dropMoreTab(TabNavigationWidget.Builder builder, Tab[] tabs,
            Operation<TabNavigationWidget.Builder> original) {
        if (!ElysiumCoreConfig.config.cosmetic.doCustomCreateWorldLayout)
            return original.call(builder, tabs);

        List<Tab> kept = new ArrayList<>();
        for (Tab tab : tabs) {
            if (this.elysiumcore$isTab(tab, "createWorld.tab.more.title") && this.elysiumcore$takeButtons(tab))
                continue;
            kept.add(tab);
        }
        return original.call(builder, kept.toArray(new Tab[0]));
    }

    @Unique
    private boolean elysiumcore$takeButtons(Tab moreTab) {
        List<ClickableWidget> buttons = new ArrayList<>();
        moreTab.forEachChild(buttons::add);
        if (buttons.size() < 2)
            return false;

        this.elysiumcore$gameRules = buttons.getFirst();
        this.elysiumcore$dataPacks = buttons.getLast();
        for (ClickableWidget button : List.of(this.elysiumcore$gameRules, this.elysiumcore$dataPacks)) {
            button.setWidth(ELYSIUMCORE$BUTTON_WIDTH);
            this.addDrawableChild(button);
        }
        return true;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$placeButtons(DrawContext context, int mouseX, int mouseY, float delta,
            CallbackInfo ci) {
        if (this.elysiumcore$gameRules == null || this.elysiumcore$dataPacks == null)
            return;

        Tab current = this.tabManager.getCurrentTab();
        int bottom = -1;
        if (current != null && this.elysiumcore$isTab(current, "createWorld.tab.game.title")) {
            for (Element child : this.children()) {
                if (child instanceof CyclingButtonWidget<?> button && button.visible)
                    bottom = Math.max(bottom, button.getY() + button.getHeight());
            }
        }

        boolean show = bottom >= 0;
        this.elysiumcore$gameRules.visible = show;
        this.elysiumcore$dataPacks.visible = show;
        if (!show)
            return;

        int x = this.width / 2 - ELYSIUMCORE$BUTTON_WIDTH / 2;
        int y = bottom + ELYSIUMCORE$GAP;
        this.elysiumcore$gameRules.setPosition(x, y);
        this.elysiumcore$dataPacks.setPosition(x, y + this.elysiumcore$gameRules.getHeight() + ELYSIUMCORE$GAP);
    }

    @Unique
    private boolean elysiumcore$isTab(Tab tab, String key) {
        return tab.getTitle().getContent() instanceof TranslatableTextContent content
                && content.getKey().equals(key);
    }
}