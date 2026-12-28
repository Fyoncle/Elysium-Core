package net.fyoncle.elysiumcore.mixin.cosmetic;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.world.level.storage.LevelSummary;

@Mixin(LevelSummary.class)
public class LevelSummaryVersionMixin {

    @ModifyReturnValue(method = "createDetails", at = @At("RETURN"))
    private Text elysiumcore$hideVersion(Text original) {
        if (!ElysiumCoreClientConfig.config.cosmetic.doHideWorldVersion || !(original instanceof MutableText details)) {
            return original;
        }

        List<Text> siblings = details.getSiblings();
        int cut = -1;
        for (int i = 0; i < siblings.size(); i++) {
            if (elysiumcore$hasVersionLabel(siblings.get(i))) {
                cut = i;
                break;
            }
        }
        if (cut < 0) {
            return original;
        }
        if (cut > 0 && ", ".equals(siblings.get(cut - 1).getString())) {
            cut--;
        }

        MutableText trimmed = details.copyContentOnly().setStyle(details.getStyle());
        for (int i = 0; i < cut; i++) {
            trimmed.append(siblings.get(i));
        }
        return trimmed;
    }

    private static boolean elysiumcore$hasVersionLabel(Text text) {
        if (text.getContent() instanceof TranslatableTextContent translatable
                && "selectWorld.version".equals(translatable.getKey())) {
            return true;
        }
        for (Text sibling : text.getSiblings()) {
            if (elysiumcore$hasVersionLabel(sibling)) {
                return true;
            }
        }
        return false;
    }
}