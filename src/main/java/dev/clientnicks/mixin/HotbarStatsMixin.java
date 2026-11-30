package dev.clientnicks.mixin;

import dev.clientnicks.ContainerSizes;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(targets="net.minecraft.client.gui.Hud")
public abstract class HotbarStatsMixin {
    @ModifyConstant(method="extractOverlayMessage",constant=@Constant(intValue=68),require=1)
    private int hael9$statHeight(int offset) { return Math.round(ContainerSizes.statOffset(offset)); }

    @Redirect(method="extractOverlayMessage",at=@At(value="INVOKE",target="Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;"),require=1)
    private Matrix3x2f hael9$scaleStats(Matrix3x2fStack pose,float x,float y) {
        float size = ContainerSizes.stats();
        return pose.translate(x,y).scale(size,size);
    }
}
