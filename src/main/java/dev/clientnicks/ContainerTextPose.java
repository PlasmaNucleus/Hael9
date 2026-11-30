package dev.clientnicks;

import net.minecraft.client.Minecraft;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** A snapshot shared by the text bounds and all glyphs in one fractional-scale text run. */
public final class ContainerTextPose extends Matrix3x2f {
    private ContainerTextPose(Matrix3x2fc pose) { super(pose); }

    public static Matrix3x2f copyForText(Matrix3x2fc pose, int x, int y) {
        if (ContainerSizes.previewScale() == 1) return new Matrix3x2f(pose);
        return copyAtResolution(pose, x, y, Minecraft.getInstance().getWindow().getGuiScale());
    }

    static Matrix3x2f copyAtResolution(Matrix3x2fc pose, int x, int y, int pixelsPerUnit) {
        float sx = pose.m00() * pixelsPerUnit;
        float sy = pose.m11() * pixelsPerUnit;
        if (pixelsPerUnit <= 0 || pose.m01() != 0 || pose.m10() != 0 ||
                (sx == Math.rint(sx) && sy == Math.rint(sy))) return new Matrix3x2f(pose);
        ContainerTextPose result = new ContainerTextPose(pose);
        float anchorX = x * sx + pose.m20() * pixelsPerUnit;
        float anchorY = y * sy + pose.m21() * pixelsPerUnit;
        result.m20 += (Math.round(anchorX) - anchorX) / pixelsPerUnit;
        result.m21 += (Math.round(anchorY) - anchorY) / pixelsPerUnit;
        return result;
    }
}
