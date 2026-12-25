package net.fyoncle.elysiumcore.mixin.compatibility;

import java.util.HashMap;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.fyoncle.elysiumcore.ElysiumCoreCommonConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import nx.pingwheel.common.config.ChannelMode;
import nx.pingwheel.common.core.ServerCore;
import nx.pingwheel.common.integration.VoiceChatWrapper;
import nx.pingwheel.common.network.PingLocationC2SPacket;
import nx.pingwheel.common.network.PingLocationS2CPacket;
import nx.pingwheel.common.platform.IPlatformNetworkService;
import xaero.pac.common.server.api.OpenPACServerAPI;

@Mixin(value = ServerCore.class, remap = false)
public class PingWheelPartyMixin {
    @Shadow
    @Final
    private static HashMap<UUID, String> PLAYER_CHANNELS;

    @ModifyExpressionValue(method = "onPingLocation", at = @At(value = "INVOKE", target = "Lnx/pingwheel/common/config/ServerConfig;getDefaultChannelMode()Lnx/pingwheel/common/config/ChannelMode;"))
    private static ChannelMode elysiumcore$partyChannelMode(ChannelMode original) {
        return ElysiumCoreCommonConfig.config.compatibility.pingWheelPartyIntegration
                ? ChannelMode.GLOBAL
                : original;
    }

    @Inject(method = "onPingLocation", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"), cancellable = true)
    private static void elysiumcore$sharePartyPing(MinecraftServer server, ServerPlayerEntity player,
            PingLocationC2SPacket packet, CallbackInfo ci, @Local PingLocationS2CPacket packetOut) {
        if (!ElysiumCoreCommonConfig.config.compatibility.pingWheelPartyIntegration)
            return;

        ci.cancel();

        var manager = OpenPACServerAPI.get(server).getPartyManager();
        var party = manager.getPartyByMember(player.getUuid());
        var voiceGroup = VoiceChatWrapper.getGroupId(player);

        for (ServerPlayerEntity recipient : server.getPlayerManager().getPlayerList()) {
            var recipientParty = manager.getPartyByMember(recipient.getUuid());
            boolean sameParty = party != null && recipientParty != null
                    && party.getId().equals(recipientParty.getId());
            boolean sameVoiceGroup = voiceGroup.isPresent()
                    && voiceGroup.equals(VoiceChatWrapper.getGroupId(recipient));

            if (recipient != player && !sameParty && !sameVoiceGroup)
                continue;

            IPlatformNetworkService.INSTANCE.sendToClient(new PingLocationS2CPacket(
                    PLAYER_CHANNELS.getOrDefault(recipient.getUuid(), ""),
                    packetOut.pos(), packetOut.entity(), packetOut.sequence(),
                    packetOut.dimension(), packetOut.author()), recipient);
        }
    }
}