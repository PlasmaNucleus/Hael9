package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={CameraType.class})
public abstract class FrontViewMixin {
    @Shadow
    private boolean firstPerson;

    @Inject(method={"cycle"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$skipFrontView(CallbackInfoReturnable<CameraType> callbackInfoReturnable) {
        if (VisualSettings.get("hideFrontView")) {
            callbackInfoReturnable.setReturnValue((this.firstPerson ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON));
        }
    }
}

