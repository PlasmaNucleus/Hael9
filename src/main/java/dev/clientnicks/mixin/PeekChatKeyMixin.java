package dev.clientnicks.mixin;

import dev.clientnicks.ChatPeekState;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardHandler.class})
public abstract class PeekChatKeyMixin {
    @Inject(method={"keyPress"}, at=@At(value="HEAD"), require=0)
    private void hael9$peekKey(long l, int n, KeyEvent keyEvent, CallbackInfo callbackInfo) {
        ChatPeekState.onKey(keyEvent.key(), n);
    }
}

