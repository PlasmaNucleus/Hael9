package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AvatarRenderer.class})
public abstract class AttachedArrowMixin {
    @Inject(method={"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"}, at=@At(value="TAIL"), require=0)
    private void hael9$noArrows(Avatar avatar, AvatarRenderState avatarRenderState, float f, CallbackInfo callbackInfo) {
        if (VisualSettings.get("disableAttachedArrows")) {
            avatarRenderState.arrowCount = 0;
        }
    }
}

