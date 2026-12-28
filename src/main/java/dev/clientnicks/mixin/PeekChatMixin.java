package dev.clientnicks.mixin;

import dev.clientnicks.ChatPeekState;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ChatComponent.class})
public abstract class PeekChatMixin {
    @ModifyVariable(method={"extractRenderState"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private ChatComponent.DisplayMode hael9$peek(ChatComponent.DisplayMode displayMode) {
        return ChatPeekState.isHeld() ? ChatComponent.DisplayMode.FOREGROUND : displayMode;
    }

    @Inject(method={"getHeight()I"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$peekHeight(CallbackInfoReturnable<Integer> callback) {
        if (ChatPeekState.isPeeking()) {
            callback.setReturnValue(ChatPeekState.height());
        }
    }
}
