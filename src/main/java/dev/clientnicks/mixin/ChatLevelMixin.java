package dev.clientnicks.mixin;

import dev.clientnicks.LevelSettings;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.gui.components.ChatComponent"})
public abstract class ChatLevelMixin {
    @Inject(method={"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"}, at={@At(value="HEAD")})
    private void clientnicks$beginChat(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int n, int n2, int n3, ChatComponent.DisplayMode displayMode, boolean bl, CallbackInfo callbackInfo) {
        LevelSettings.beginChat();
    }

    @Inject(method={"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"}, at={@At(value="RETURN")})
    private void clientnicks$endChat(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int n, int n2, int n3, ChatComponent.DisplayMode displayMode, boolean bl, CallbackInfo callbackInfo) {
        LevelSettings.endContext();
    }
}

