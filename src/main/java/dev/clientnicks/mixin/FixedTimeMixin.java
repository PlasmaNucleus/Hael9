package dev.clientnicks.mixin;

import dev.clientnicks.LocalTime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.world.level.Level"})
public abstract class FixedTimeMixin {
    @Inject(method={"getDayTime"}, at=@At(value="RETURN"), require=0, cancellable=true)
    private void hael9$fixedTime(CallbackInfoReturnable callbackInfoReturnable) {
        if (this.getClass().getName().contains("ClientLevel")) {
            callbackInfoReturnable.setReturnValue(LocalTime.override((Long)callbackInfoReturnable.getReturnValue()));
        }
    }
}

