package dev.clientnicks.mixin;

import dev.clientnicks.MageBeamTracks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.Minecraft"})
public abstract class MageBeamTickMixin {
    @Inject(method={"tick"}, at=@At(value="TAIL"), require=0)
    private void hael9$gameTick(CallbackInfo callbackInfo) {
        MageBeamTracks.tick();
    }
}

