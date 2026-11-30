package dev.clientnicks.mixin;

import dev.clientnicks.MageBeamTracks;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.network.Connection"})
public abstract class MageParticlesMixin {
    @Inject(method={"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V"}, at=@At(value="HEAD"), require=0, cancellable=true)
    private void hael9$mageParticlePacket(ChannelHandlerContext channelHandlerContext, Packet packet, CallbackInfo callbackInfo) {
        MageBeamTracks.onParticlePacket(packet);
    }
}

