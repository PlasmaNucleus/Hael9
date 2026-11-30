package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class ItemAnimationMixin {
    @Inject(method={"submitArmWithItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V", ordinal=1), require=0)
    private void hael9$itemTransform(PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, CallbackInfo callbackInfo) {
        if (!VisualSettings.get("itemAnimations")) {
            return;
        }
        float f5 = Math.max(0.25f, Math.min(2.0f, VisualSettings.value("itemScale", 1.0f)));
        float f6 = VisualSettings.value("itemHeight", 0.0f);
        float f7 = VisualSettings.value("itemX", 0.0f);
        poseStack.translate((double)f7, (double)f6, 0.0);
        poseStack.scale(f5, f5, f5);
        float f8 = VisualSettings.value("swingIntensity", 1.0f);
        if (f8 != 1.0f) {
            poseStack.translate(0.0, (double)Math.max(-0.2f, Math.min(0.2f, f3 * (1.0f - f8) * 0.16f)), 0.0);
        }
    }
}

