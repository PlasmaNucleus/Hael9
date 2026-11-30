package dev.clientnicks.mixin;

import dev.clientnicks.InventorySearch;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"}, priority=2000)
public abstract class SearchGuardCreativeModeInventoryScreenMixin {
    @Inject(method={"charTyped(Lnet/minecraft/client/input/CharacterEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$search$charTyped(CharacterEvent characterEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.character(this, characterEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$search$keyPressed(KeyEvent keyEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.keyEvent(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method={"mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$search$mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }
}

