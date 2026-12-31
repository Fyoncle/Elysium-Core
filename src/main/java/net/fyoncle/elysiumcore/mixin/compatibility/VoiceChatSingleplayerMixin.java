package net.fyoncle.elysiumcore.mixin.compatibility;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.Packet;
import de.maxhenkel.voicechat.net.RequestSecretPacket;
import net.fyoncle.elysiumcore.ElysiumCoreClientConfig;
import net.minecraft.client.MinecraftClient;

@Mixin(value = ClientServerNetManager.class, remap = false)
public abstract class VoiceChatSingleplayerMixin {

    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private static void elysiumcore$disableInSingleplayer(Packet<?> packet, CallbackInfo ci) {
        if (!(packet instanceof RequestSecretPacket)
                || !ElysiumCoreClientConfig.config.compatibility.disableVoiceChatInSingleplayer) {
            return;
        }

        var server = MinecraftClient.getInstance().getServer();
        if (server != null && !server.isRemote()) {
            ci.cancel();
        }
    }
}