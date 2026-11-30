package dev.clientnicks.mixin;

import dev.clientnicks.LbTimer;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Connection.class})
public abstract class LbServerTickMixin {
    @Inject(method={"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/Connection;genericsFtw(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;)V")}, require=0)
    private void hael9$onPacket(ChannelHandlerContext channelHandlerContext, Packet packet, CallbackInfo callbackInfo) {
        if (packet instanceof ClientboundPingPacket && ((ClientboundPingPacket)packet).getId() != 0) {
            LbTimer.onServerTick();
        }
    }
}

