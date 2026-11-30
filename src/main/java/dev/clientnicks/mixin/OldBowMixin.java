package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class OldBowMixin {
    @Inject(method={"submitArmWithItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", ordinal=1, shift=At.Shift.AFTER), require=0)
    private void hael9$oldBow(PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, CallbackInfo callbackInfo) {
        if (!(VisualSettings.oldBowEnabled && itemStack.is(Items.BOW) && playerRenderState.avatarRenderState != null && playerRenderState.avatarRenderState.isUsingItem && playerRenderState.avatarRenderState.useItemHand == interactionHand)) {
            return;
        }
        float f5 = interactionHand == InteractionHand.MAIN_HAND ? 1.0f : -1.0f;
        poseStack.translate((double)f5 * 0.035, 0.012, -0.055);
        poseStack.rotateDegrees(Axis.YP, f5 * 5.0f);
        poseStack.rotateDegrees(Axis.XP, -5.0f);
    }
}

