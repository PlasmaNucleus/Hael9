package dev.clientnicks.mixin;

import dev.clientnicks.SwordPoseHelper;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerModel.class})
public abstract class SwordPoseThirdMixin {
    @Inject(method={"setupAnim"}, at=@At(value="TAIL"), require=0)
    private void hael9$SwordPoseThirdMixin(AvatarRenderState avatarRenderState, CallbackInfo callbackInfo) {
        SwordPoseHelper.third(this, avatarRenderState);
    }
}

