package dev.clientnicks.mixin;

import dev.clientnicks.SlotBinding;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AbstractContainerScreen"}, priority=1100)
public abstract class SlotBindingInputMixin {
    @Inject(method={"keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$bindingKey(KeyEvent keyEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (SlotBinding.key(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$bindingMouse(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable callbackInfoReturnable) {
        if (SlotBinding.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$bindingSwap(Slot slot, int n, int n2, ContainerInput containerInput, CallbackInfo callbackInfo) {
        if (SlotBinding.click(this, slot, n, n2, (Object)containerInput)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"removed()V"}, cancellable=false, require=1, at={@At(value="HEAD")})
    private void hael9$bindingClose(CallbackInfo callbackInfo) {
        SlotBinding.close(this);
    }
}

