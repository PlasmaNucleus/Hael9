package dev.clientnicks.mixin;

import dev.clientnicks.LocalTime;
import dev.clientnicks.VisualSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"net.minecraft.client.ClientClockManager$ClientClockInstance"})
public abstract class FixedClockMixin {
    @Inject(method={"totalTicks"}, at=@At(value="RETURN"), cancellable=true, require=0)
    private void hael9$time(CallbackInfoReturnable callbackInfoReturnable) {
        if (VisualSettings.get("timeChanger")) {
            Long l = LocalTime.override((Long)callbackInfoReturnable.getReturnValue());
            callbackInfoReturnable.setReturnValue(l);
        }
    }

    @Inject(method={"partialTick"}, at=@At(value="RETURN"), cancellable=true, require=0)
    private void hael9$partial(CallbackInfoReturnable callbackInfoReturnable) {
        if (VisualSettings.get("timeChanger")) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(0.0f));
        }
    }
}

