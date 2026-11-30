package dev.clientnicks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.clientnicks.SwordAttack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class SwordPoseFirstMixin {
    @Inject(method={"applyItemArmTransform"}, at=@At(value="TAIL"), require=0)
    private void hael9$SwordPoseFirstMixin(PoseStack poseStack, HumanoidArm humanoidArm, float f, CallbackInfo callbackInfo) {
        if (SwordAttack.shouldBlockPose() && humanoidArm == HumanoidArm.RIGHT) {
            poseStack.translate(-0.042f, -0.025f, 0.0f);
            poseStack.rotateDegrees(Axis.YP, 110.0f);
            poseStack.rotateDegrees(Axis.XP, -70.0f);
            poseStack.rotateDegrees(Axis.ZP, -40.0f);
            poseStack.scale(1.18f, 1.18f, 1.18f);
        }
    }
}

