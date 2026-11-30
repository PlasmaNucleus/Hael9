package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.clientnicks.SwordAttack;
import dev.clientnicks.VisualSettings;
import java.util.Locale;
import net.minecraft.client.Minecraft;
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
public abstract class SwordBlockMixin {
    @Inject(method={"submitArmWithItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V", ordinal=1), require=0)
    private void hael9$swordBlock(PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, CallbackInfo callbackInfo) {
        if (!VisualSettings.get("swordBlock") || interactionHand != InteractionHand.MAIN_HAND || itemStack == null || itemStack.isEmpty()) {
            return;
        }
        if (!((Object)itemStack.getItem()).toString().toLowerCase(Locale.ROOT).contains("sword")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options != null && SwordAttack.isBlockingWithoutAttack(minecraft.options.keyUse)) {
            poseStack.translate(-0.18, -0.09, -0.1);
            poseStack.rotateDegrees(Axis.YP, -52.0f);
            poseStack.rotateDegrees(Axis.ZP, -38.0f);
        }
    }
}

