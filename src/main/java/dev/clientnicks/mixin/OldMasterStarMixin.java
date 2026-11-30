package dev.clientnicks.mixin;

import dev.clientnicks.OldMasterStar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.world.item.ItemStack"}, priority=1100)
public abstract class OldMasterStarMixin {
    @Inject(method={"getCustomName()Lnet/minecraft/network/chat/Component;"}, cancellable=true, require=1, at={@At(value="RETURN")})
    private void hael9$oldMasterStar(CallbackInfoReturnable callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(OldMasterStar.transform(callbackInfoReturnable.getReturnValue()));
    }
}

