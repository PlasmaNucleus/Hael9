package dev.clientnicks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.clientnicks.RagAxe;
import dev.clientnicks.VenomStacks;
import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Packets inside a bundle are handled here instead of through the packet processor. */
@Mixin(ClientPacketListener.class)
public abstract class RagAxeBundleMixin {
    @WrapOperation(method = "handleBundlePacket", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/Packet;handle(Lnet/minecraft/network/PacketListener;)V"))
    private void hael9$ragAxeBundled(Packet<?> packet, PacketListener listener, Operation<Void> original) {
        TerminalSolver.onPacket(packet);
        RagAxe.onPacket(packet);
        VenomStacks.onPacket(packet);
        original.call(packet, listener);
    }
}
