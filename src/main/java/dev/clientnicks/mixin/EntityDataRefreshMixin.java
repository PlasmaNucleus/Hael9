package dev.clientnicks.mixin;

import dev.clientnicks.StarMobWorld;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Name tags change through entity-data packets; Star Mob Highlight rescans when one arrives. */
@Mixin(ClientPacketListener.class)
public abstract class EntityDataRefreshMixin {
    @Inject(method = "handleSetEntityData", at = @At("RETURN"))
    private void hael9$refreshStarMobs(ClientboundSetEntityDataPacket packet, CallbackInfo ci) {
        StarMobWorld.onEntityDataChanged();
    }
}
