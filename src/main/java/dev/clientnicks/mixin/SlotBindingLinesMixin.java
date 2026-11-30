package dev.clientnicks.mixin;

import dev.clientnicks.SlotBinding;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen"}, priority=1100)
public abstract class SlotBindingLinesMixin {
    @Inject(method={"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"}, cancellable=false, require=1, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V", ordinal=0, shift=At.Shift.AFTER)})
    private void hael9$bindingLines(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        SlotBinding.draw(this, guiGraphicsExtractor, n, n2);
    }
}

