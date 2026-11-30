package dev.clientnicks.mixin;

import dev.clientnicks.OffhandHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AbstractContainerScreen.class})
public abstract class HideOffhandMixin {
    @Inject(method={"extractSlot"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$hideOffhand(GuiGraphicsExtractor guiGraphicsExtractor, Slot slot, int n, int n2, CallbackInfo callbackInfo) {
        OffhandHelper.hide(this, slot, callbackInfo);
    }
}

