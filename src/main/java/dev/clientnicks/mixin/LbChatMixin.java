package dev.clientnicks.mixin;

import dev.clientnicks.LbTimer;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ChatComponent.class})
public abstract class LbChatMixin {
    @Inject(method={"addServerSystemMessage"}, at=@At(value="HEAD"), require=0)
    private void hael9$LbChatMixin(Component component, CallbackInfo callbackInfo) {
        LbTimer.onChat(component);
    }
}

