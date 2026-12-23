package dev.clientnicks.mixin;

import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Silences Hypixel's click sound in terminals. HEAD runs on the network thread, before the packet is queued. */
@Mixin(ClientPacketListener.class)
public abstract class TerminalSoundMixin {
    @Inject(method = "handleSoundEvent", at = @At("HEAD"), cancellable = true, require = 0)
    private void hael9$terminalSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (TerminalSolver.replacesSound(packet)) {
            ci.cancel();
        }
    }
}
