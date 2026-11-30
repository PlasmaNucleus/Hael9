package dev.clientnicks.mixin;

import dev.clientnicks.InventorySearch;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.gui.screens.inventory.StonecutterScreen"}, priority=2000)
public abstract class SearchGuardStonecutterScreenMixin {
    @Inject(method={"mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"}, cancellable=true, require=1, at={@At(value="HEAD")})
    private void hael9$search$mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable callbackInfoReturnable) {
        if (InventorySearch.mouse(this, mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue(Boolean.TRUE);
        }
    }
}

