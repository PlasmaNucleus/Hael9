package dev.clientnicks.mixin;

import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sends clicks and keys in a Floor 7 terminal to {@link TerminalSolver} while its custom screen is shown. */
@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AbstractContainerScreen"}, priority=900)
public abstract class TerminalInputMixin {
    @Inject(method={"keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$terminalKey(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (TerminalSolver.key(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$terminalMouse(MouseButtonEvent mouseButtonEvent, boolean doubleClick, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (TerminalSolver.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }
}
