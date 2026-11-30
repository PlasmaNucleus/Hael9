package dev.clientnicks.mixin;

import dev.clientnicks.InventorySearch;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AbstractContainerScreen"}, priority=2000)
public abstract class InventoryContainerInputMixin {
    @Inject(method={"keyPressed"}, at=@At(value="HEAD"), require=0, cancellable=true)
    private void hael9$containerKey(KeyEvent keyEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.keyEvent(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method={"charTyped"}, at=@At(value="HEAD"), require=0, cancellable=true)
    private void hael9$containerChar(CharacterEvent characterEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.character(this, characterEvent)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method={"mouseClicked"}, at=@At(value="HEAD"), require=0, cancellable=true)
    private void hael9$containerMouse(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method={"extractRenderState"}, at=@At(value="TAIL"), require=0, cancellable=true)
    private void hael9$containerOverlay(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        InventorySearch.draw(this, guiGraphicsExtractor);
    }
}

