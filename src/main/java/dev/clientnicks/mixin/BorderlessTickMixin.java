package dev.clientnicks.mixin;

import dev.clientnicks.BorderlessBridge;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Minecraft.class})
public abstract class BorderlessTickMixin {
    @Inject(method={"tick"}, at=@At(value="TAIL"), require=0)
    private void hael9$syncWindowMode(CallbackInfo callbackInfo) {
        BorderlessBridge.applyIfChanged();
    }
}

