package dev.clientnicks.mixin;

import dev.clientnicks.RagAxe;
import dev.clientnicks.VenomStacks;
import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every packet the client thread handles (outside bundles) passes through here. */
@Mixin(targets = "net.minecraft.network.PacketProcessor$ListenerAndPacket")
public abstract class RagAxePacketMixin<T extends PacketListener> {
    @Shadow @Final private Packet<T> packet;

    @Inject(method = "handle", at = @At("HEAD"), require = 0)
    private void hael9$ragAxePacket(CallbackInfo ci) {
        TerminalSolver.onPacket(packet);
        RagAxe.onPacket(packet);
        VenomStacks.onPacket(packet);
    }
}
