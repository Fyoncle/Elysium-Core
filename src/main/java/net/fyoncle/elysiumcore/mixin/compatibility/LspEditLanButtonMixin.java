package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.List;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

@Pseudo
@Mixin(targets = "rikka.lanserverproperties.OpenToLanScreenEx", remap = false)
public abstract class LspEditLanButtonMixin {

    @WrapOperation(method = "initPauseScreen", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private static void elysiumcore$replaceReportingButton(
            Consumer<Object> adder, Object widget, Operation<Void> original,
            @Local(argsOnly = true) List<?> children) {
        if (ElysiumCoreClientConfig.config.compatibility.lspEditLanButton
                && widget instanceof ButtonWidget lanButton) {
            for (Object child : children) {
                if (child instanceof ButtonWidget reportingButton
                        && reportingButton.getMessage().equals(Text.translatable("menu.playerReporting"))) {
                    reportingButton.visible = false;
                    reportingButton.active = false;

                    original.call(adder, ButtonWidget.builder(
                            Text.translatable("elysiumcore.edit_lan"), button -> lanButton.onPress())
                            .dimensions(reportingButton.getX(), reportingButton.getY(),
                                    reportingButton.getWidth(), reportingButton.getHeight())
                            .build());
                    return;
                }
            }
        }

        original.call(adder, widget);
    }
}