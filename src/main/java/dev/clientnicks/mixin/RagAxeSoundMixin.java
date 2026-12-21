package dev.clientnicks.mixin;

import dev.clientnicks.RagAxe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hands sound packets to Rag Axe. TAIL only runs on the client thread, after the off-thread pass re-queues itself. */
@Mixin(ClientPacketListener.class)
public abstract class RagAxeSoundMixin {
    @Inject(method = "handleSoundEvent", at = @At("TAIL"), require = 0)
    private void hael9$ragAxeSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        RagAxe.onSound(packet);
    }
}
