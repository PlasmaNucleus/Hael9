package dev.clientnicks.mixin;

import dev.clientnicks.TextReplacer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EditBox.class})
public class EditBoxMixin {
    @Inject(method={"extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"}, at={@At(value="HEAD")}, require=0)
    private void clientnicks$begin(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        TextReplacer.bypass = true;
    }

    @Inject(method={"extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"}, at={@At(value="RETURN")}, require=0)
    private void clientnicks$end(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        TextReplacer.bypass = false;
    }
}

