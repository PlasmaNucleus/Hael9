package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Camera.class})
public abstract class FastCrouchMixin {
    @Shadow
    private float eyeHeight;
    @Shadow
    private float eyeHeightOld;
    @Shadow
    private Entity entity;

    @Inject(method={"tick"}, at=@At(value="TAIL"), require=0)
    private void hael9$instantCrouch(CallbackInfo callbackInfo) {
        if (VisualSettings.fastCrouchEnabled && this.entity instanceof LocalPlayer) {
            float f;
            this.eyeHeight = f = this.entity.getEyeHeight();
            this.eyeHeightOld = f;
        }
    }
}

