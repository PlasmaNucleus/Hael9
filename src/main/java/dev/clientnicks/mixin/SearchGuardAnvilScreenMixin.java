package dev.clientnicks.mixin;

import dev.clientnicks.InventorySearch;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.AnvilScreen"}, priority=2000)
public abstract class SearchGuardAnvilScreenMixin {
    @Inject(method={"keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$search$keyPressed(KeyEvent keyEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.keyEvent(this, keyEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }
}

