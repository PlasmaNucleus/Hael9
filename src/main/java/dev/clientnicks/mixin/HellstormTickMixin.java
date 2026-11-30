package dev.clientnicks.mixin;

import dev.clientnicks.HellstormTimer;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl"})
public abstract class HellstormTickMixin {
    @Inject(method={"handlePing(Lnet/minecraft/network/protocol/common/ClientboundPingPacket;)V"}, require=1, at={@At(value="RETURN")})
    private void hael9$hellstormTick(ClientboundPingPacket clientboundPingPacket, CallbackInfo callbackInfo) {
        if (clientboundPingPacket.getId() != 0) {
            HellstormTimer.onServerTick();
        }
    }
}

