package dev.clientnicks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.clientnicks.render.WorldRenderTypes;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class StandaloneBoxes {
    private static PoseStack cameraRelativePose(LevelRenderContext context, double x, double y, double z) {
        Vec3 camera = context.levelState().cameraRenderState.pos;
        PoseStack stack = context.poseStack();
        stack.pushPose();
        stack.translate(x - camera.x, y - camera.y, z - camera.z);
        return stack;
    }

    public static void drawFilledBox(LevelRenderContext context, AABB box, float[] rgba) {
        StandaloneBoxes.drawFilledBox(context, box, rgba, false);
    }

    public static void drawFilledBox(LevelRenderContext context, AABB box, float[] rgba, boolean throughWalls) {
        if (rgba[3] == 0.0f) {
            return;
        }
        PoseStack stack = StandaloneBoxes.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, throughWalls ? WorldRenderTypes.BOX_XRAY : WorldRenderTypes.BOX, (pose, consumer) -> StandaloneBoxes.fillBox(pose.pose(), consumer, box, rgba));
        stack.popPose();
    }

    /** Draws a straight line of {@code width} pixels between two world points, visible through walls. */
    public static void drawLine(LevelRenderContext context, Vec3 from, Vec3 to, float[] rgba, float width) {
        if (rgba[3] == 0.0f) {
            return;
        }
        PoseStack stack = StandaloneBoxes.cameraRelativePose(context, 0.0, 0.0, 0.0);
        Vec3 direction = to.subtract(from).normalize();
        context.submitNodeCollector().submitCustomGeometry(stack, WorldRenderTypes.LINE_XRAY, (pose, consumer) -> {
            consumer.addVertex(pose, (float) from.x, (float) from.y, (float) from.z).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                    .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(width);
            consumer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                    .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(width);
        });
        stack.popPose();
    }

    /** Draws connected line segments through {@code points}, hidden behind blocks like normal geometry. */
    public static void drawPath(LevelRenderContext context, List<Vec3> points, float[] rgba, float width) {
        if (rgba[3] == 0.0f || points.size() < 2) {
            return;
        }
        PoseStack stack = StandaloneBoxes.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, WorldRenderTypes.LINE, (pose, consumer) -> {
            for (int i = 1; i < points.size(); i++) {
                Vec3 from = points.get(i - 1);
                Vec3 to = points.get(i);
                Vec3 direction = to.subtract(from);
                if (direction.lengthSqr() < 1.0E-12) {
                    continue;
                }
                direction = direction.normalize();
                consumer.addVertex(pose, (float) from.x, (float) from.y, (float) from.z).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                        .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(width);
                consumer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                        .setNormal(pose, (float) direction.x, (float) direction.y, (float) direction.z).setLineWidth(width);
            }
        });
        stack.popPose();
    }

    private static void quad(Matrix4f matrix, VertexConsumer consumer, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, float r, float g, float b, float a) {
        consumer.addVertex((Matrix4fc)matrix, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x3, (float)y3, (float)z3).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x4, (float)y4, (float)z4).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
    }

    private static void fillBox(Matrix4f matrix, VertexConsumer consumer, AABB box, float[] rgba) {
        if (rgba[3] == 0.0f) {
            return;
        }
        float r = rgba[0];
        float g = rgba[1];
        float b = rgba[2];
        float a = rgba[3];
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;
        StandaloneBoxes.quad(matrix, consumer, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);
        StandaloneBoxes.quad(matrix, consumer, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
        StandaloneBoxes.quad(matrix, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, r, g, b, a);
        StandaloneBoxes.quad(matrix, consumer, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, a);
        StandaloneBoxes.quad(matrix, consumer, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
        StandaloneBoxes.quad(matrix, consumer, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
    }
}

