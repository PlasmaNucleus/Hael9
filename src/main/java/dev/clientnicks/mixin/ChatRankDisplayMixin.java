package dev.clientnicks.mixin;

import dev.clientnicks.ChatRankFormatter;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={ChatComponent.class})
public abstract class ChatRankDisplayMixin {
    @ModifyArg(method={"addMessage"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/multiplayer/chat/GuiMessage;<init>(ILnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V"), index=1, require=0)
    private Component hael9$formatDisplayedMessage(Component component) {
        return (Component)ChatRankFormatter.format(component);
    }
}

