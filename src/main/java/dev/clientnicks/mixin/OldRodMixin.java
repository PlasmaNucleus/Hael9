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
public abstract class OldRodMixin {
    @Inject(method={"submitArmWithItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V", ordinal=1), require=0)
    private void hael9$oldRod(PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, CallbackInfo callbackInfo) {
        if (VisualSettings.oldRodEnabled && itemStack != null && itemStack.is(Items.FISHING_ROD)) {
            float f5 = interactionHand == InteractionHand.MAIN_HAND ? 1.0f : -1.0f;
            poseStack.translate((double)(f5 * 0.11f), -0.025, -0.105);
            poseStack.rotateDegrees(Axis.YP, f5 * 0.0f);
            poseStack.rotateDegrees(Axis.ZP, f5 * 0.0f);
            poseStack.scale(1.0f, 1.0f, 1.0f);
        }
    }
}

