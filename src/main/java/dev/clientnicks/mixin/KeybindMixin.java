package dev.clientnicks.mixin;

import dev.clientnicks.CommandBindings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardHandler.class})
public abstract class KeybindMixin {
    @Inject(method={"keyPress"}, at=@At(value="HEAD"), require=0)
    private void hael9$keyPress(long l, int n, KeyEvent keyEvent, CallbackInfo callbackInfo) {
        if (n == 1) {
            CommandBindings.pressed(keyEvent.key());
        }
    }
}

