package dev.clientnicks.mixin;

import dev.clientnicks.LeapMenu;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sends clicks and keys in the Spirit Leap chest to {@link LeapMenu} while the custom menu is shown. */
@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AbstractContainerScreen"}, priority=900)
public abstract class LeapMenuInputMixin {
    @Inject(method={"keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$leapKey(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (LeapMenu.key(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$leapMouse(MouseButtonEvent mouseButtonEvent, boolean doubleClick, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (LeapMenu.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }
}
