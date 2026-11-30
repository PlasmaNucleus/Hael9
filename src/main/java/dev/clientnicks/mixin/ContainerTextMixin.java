package dev.clientnicks.mixin;

import dev.clientnicks.ContainerTextPose;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiGraphicsExtractor.class)
public abstract class ContainerTextMixin {
    @Redirect(method="text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
            at=@At(value="NEW", target="(Lorg/joml/Matrix3x2fc;)Lorg/joml/Matrix3x2f;"), require=1)
    private Matrix3x2f hael9$textPose(Matrix3x2fc pose, Font font, FormattedCharSequence text,
            int x, int y, int color, boolean shadow) {
        return ContainerTextPose.copyForText(pose, x, y);
    }
}
