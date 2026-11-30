package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class HandSwayMixin {
    @Inject(method={"submitHandsWithItems"}, at=@At(value="HEAD"), require=0)
    private void hael9$removeSway(float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, CallbackInfo callbackInfo) {
        if (VisualSettings.noHandSwayEnabled) {
            firstPersonHandsAndItemsRenderState.xBob = firstPersonHandsAndItemsRenderState.viewXRot;
            firstPersonHandsAndItemsRenderState.yBob = firstPersonHandsAndItemsRenderState.viewYRot;
        }
    }
}

