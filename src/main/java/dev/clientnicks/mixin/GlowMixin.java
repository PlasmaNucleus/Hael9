package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public abstract class GlowMixin {
    @Inject(method={"isCurrentlyGlowing"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$noGlow(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (VisualSettings.get("disableGlowing")) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }
}

