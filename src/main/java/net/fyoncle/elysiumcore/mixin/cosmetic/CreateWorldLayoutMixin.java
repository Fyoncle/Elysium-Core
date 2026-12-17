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
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldLayoutMixin extends Screen {

    @Unique
    private static final int ELYSIUMCORE$GAP = 8;
    @Unique
    private static final int ELYSIUMCORE$MARGIN = 4;
    @Unique
    private static final int ELYSIUMCORE$LIFT = 12;

    @Shadow
    @Final
    private TabManager tabManager;
    @Shadow
    @Final
    private ThreePartsLayoutWidget layout;

    @Unique
    private ClickableWidget elysiumcore$gameRules;
    @Unique
    private ClickableWidget elysiumcore$dataPacks;
    @Unique
    private Tab elysiumcore$lastTab;
    @Unique
    private int elysiumcore$lastAnchorY = Integer.MIN_VALUE;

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
        this.elysiumcore$lastAnchorY = Integer.MIN_VALUE;
        this.addDrawableChild(this.elysiumcore$gameRules);
        this.addDrawableChild(this.elysiumcore$dataPacks);
        return true;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$layout(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        boolean center = ElysiumCoreConfig.config.cosmetic.doCenteredScreens;
        if (!center && this.elysiumcore$gameRules == null)
            return;

        Tab current = this.tabManager.getCurrentTab();
        if (current != this.elysiumcore$lastTab) {
            this.elysiumcore$lastTab = current;
            this.elysiumcore$lastAnchorY = Integer.MIN_VALUE;
        }

        int headerBottom = this.layout.getHeaderHeight();
        int footerTop = this.height - this.layout.getFooterHeight();
        boolean gameTab = current != null && this.elysiumcore$isTab(current, "createWorld.tab.game.title");
        boolean haveButtons = this.elysiumcore$gameRules != null && this.elysiumcore$dataPacks != null;

        List<ClickableWidget> content = new ArrayList<>();
        ClickableWidget left = null;
        ClickableWidget right = null;
        int rowY = Integer.MIN_VALUE;
        for (Element child : this.children()) {
            if (!(child instanceof ClickableWidget widget) || !widget.visible)
                continue;
            if (widget == this.elysiumcore$gameRules || widget == this.elysiumcore$dataPacks)
                continue;
            if (widget.getY() < headerBottom || widget.getY() >= footerTop)
                continue;
            content.add(widget);

            if (gameTab && widget instanceof CyclingButtonWidget<?>) {
                if (widget.getY() > rowY) {
                    rowY = widget.getY();
                    left = widget;
                    right = widget;
                } else if (widget.getY() == rowY) {
                    if (widget.getX() < left.getX())
                        left = widget;
                    if (widget.getX() > right.getX())
                        right = widget;
                }
            }
        }

        if (haveButtons) {
            boolean show = gameTab && left != null && left != right;
            this.elysiumcore$gameRules.visible = show;
            this.elysiumcore$dataPacks.visible = show;
            if (show) {
                int y = left.getY() + left.getHeight() + ELYSIUMCORE$GAP;
                this.elysiumcore$gameRules.setWidth(left.getWidth());
                this.elysiumcore$gameRules.setPosition(left.getX(), y);
                this.elysiumcore$dataPacks.setWidth(right.getWidth());
                this.elysiumcore$dataPacks.setPosition(right.getX(), y);
                content.add(this.elysiumcore$gameRules);
                content.add(this.elysiumcore$dataPacks);
            }
        }

        if (!center || content.isEmpty())
            return;

        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (ClickableWidget widget : content) {
            top = Math.min(top, widget.getY());
            bottom = Math.max(bottom, widget.getY() + widget.getHeight());
        }
        if (top == this.elysiumcore$lastAnchorY)
            return;

        int free = footerTop - headerBottom;
        int blockHeight = bottom - top;
        int target = blockHeight + 2 * ELYSIUMCORE$MARGIN >= free
                ? headerBottom + ELYSIUMCORE$MARGIN
                : headerBottom + (free - blockHeight) / 2 - ELYSIUMCORE$LIFT;
        int dy = target - top;
        if (dy != 0) {
            for (ClickableWidget widget : content)
                widget.setY(widget.getY() + dy);
        }
        this.elysiumcore$lastAnchorY = top + dy;
    }

    @Unique
    private boolean elysiumcore$isTab(Tab tab, String key) {
        return tab.getTitle().getContent() instanceof TranslatableTextContent content
                && content.getKey().equals(key);
    }
}