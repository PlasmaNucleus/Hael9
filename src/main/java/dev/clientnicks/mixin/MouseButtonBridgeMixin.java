package dev.clientnicks.mixin;

import dev.clientnicks.MouseInputBridge;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.MouseHandler"})
public abstract class MouseButtonBridgeMixin {
    @Inject(method={"onButton"}, at=@At(value="HEAD"), require=0)
    private void hael9$mouse(long l, MouseButtonInfo mouseButtonInfo, int n, CallbackInfo callbackInfo) {
        MouseInputBridge.onButton(mouseButtonInfo, n);
    }
}

