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

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.fyoncle.elysiumcore.utility.ScreenCentering;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AbstractTextWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

@Mixin(GameMenuScreen.class)
public abstract class PauseMenuLayoutMixin extends Screen {

    @Shadow
    @Final
    private boolean showMenu;

    @Unique
    private boolean elysiumcore$centered;

    protected PauseMenuLayoutMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void elysiumcore$removeTitle(CallbackInfo ci) {
        this.elysiumcore$centered = false;
        if (!ElysiumCoreClientConfig.config.cosmetic.hideGameMenuTitle || !this.showMenu)
            return;

        for (Element child : new ArrayList<>(this.children())) {
            if (child instanceof AbstractTextWidget text && text.getMessage().equals(this.title))
                this.remove(text);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void elysiumcore$centerButtons(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.elysiumcore$centered)
            return;
        this.elysiumcore$centered = true;
        if (!ElysiumCoreClientConfig.config.cosmetic.doCenteredScreens || !this.showMenu)
            return;

        int header = 0;
        List<ClickableWidget> content = new ArrayList<>();

        for (Element child : this.children()) {
            if (!(child instanceof ClickableWidget widget) || !widget.visible)
                continue;

            if (widget instanceof AbstractTextWidget text) {
                if (text.getMessage().equals(this.title)) {
                    header = Math.max(header, text.getY() + text.getHeight() + 4);
                }
                continue;
            }

            int middle = widget.getY() + widget.getHeight() / 2;
            if (middle >= this.height / 10 && middle <= this.height * 9 / 10)
                content.add(widget);
        }

        ScreenCentering.arrange(content, header, this.height, true);
    }
}