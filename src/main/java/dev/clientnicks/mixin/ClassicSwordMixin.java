package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.clientnicks.VisualFeatureSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class ClassicSwordMixin {
    @Invoker(value="swingArm")
    protected abstract void ziyno$invokeSwingArm(float var1, PoseStack var2, int var3, HumanoidArm var4);

    @Invoker(value="applyItemArmAttackTransform")
    protected abstract void ziyno$invokeItemArmAttackTransform(PoseStack var1, HumanoidArm var2, float var3);

    @Redirect(method={"submitArmWithItem"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"))
    private void ziyno$renderSwingWhileBlocking(FirstPersonHandsAndItemsRenderer instance, float swingProgress, PoseStack poseStack, int armX, HumanoidArm arm) {
        if (ClassicSwordMixin.ziyno$isSwordBlocking()) {
            this.ziyno$invokeItemArmAttackTransform(poseStack, arm, swingProgress);
        } else {
            this.ziyno$invokeSwingArm(swingProgress, poseStack, armX, arm);
        }
    }

    @Inject(method={"applyItemArmTransform"}, at={@At(value="TAIL")})
    private void ziyno$applySwordBlock(PoseStack poseStack, HumanoidArm arm, float equipProgress, CallbackInfo ci) {
        if (!ClassicSwordMixin.ziyno$isSwordBlocking() || arm != HumanoidArm.RIGHT) {
            return;
        }
        poseStack.translate(-0.045f, -0.035f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, 120.0f);
        poseStack.rotateDegrees(Axis.XP, -76.0f);
        poseStack.rotateDegrees(Axis.ZP, -45.0f);
        poseStack.scale(1.23f, 1.23f, 1.23f);
    }

    private static boolean ziyno$isSwordBlocking() {
        Minecraft client = Minecraft.getInstance();
        return client.player != null && VisualFeatureSupport.swordBlock() && client.player.getMainHandItem().is(ItemTags.SWORDS) && client.options.keyUse.isDown();
    }
}

