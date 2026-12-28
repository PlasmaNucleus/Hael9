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
    private static final float EDGE_WIDTH = 2.5f;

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

    /**
     * Draws a box in a style, visible through walls. The opacity in {@code rgba} counts for all of it: lines
     * are drawn stronger than that because they are thin, and the middle of a filled outline weaker, so that its lines stand out.
     */
    public static void drawBox(LevelRenderContext context, AABB box, float[] rgba, BoxStyle style) {
        if (style == BoxStyle.FILL) {
            drawFilledBox(context, box, rgba, true);
            return;
        }
        if (rgba[3] == 0.0f) {
            return;
        }
        if (style == BoxStyle.FILLED_OUTLINE) {
            drawFilledBox(context, box, new float[]{rgba[0], rgba[1], rgba[2], rgba[3] * 0.5f}, true);
        }
        drawEdges(context, box, new float[]{rgba[0], rgba[1], rgba[2], (float) Math.pow(rgba[3], 0.25)});
    }

    /** Draws the 12 edges of a box, visible through walls. */
    private static void drawEdges(LevelRenderContext context, AABB box, float[] rgba) {
        float[] x = {(float) box.minX, (float) box.maxX};
        float[] y = {(float) box.minY, (float) box.maxY};
        float[] z = {(float) box.minZ, (float) box.maxZ};
        PoseStack stack = StandaloneBoxes.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, WorldRenderTypes.LINE_XRAY, (pose, consumer) -> {
            for (int a = 0; a < 2; a++) {
                for (int b = 0; b < 2; b++) {
                    edge(pose, consumer, x[0], y[a], z[b], x[1], y[a], z[b], 1, 0, 0, rgba);
                    edge(pose, consumer, x[a], y[0], z[b], x[a], y[1], z[b], 0, 1, 0, rgba);
                    edge(pose, consumer, x[a], y[b], z[0], x[a], y[b], z[1], 0, 0, 1, rgba);
                }
            }
        });
        stack.popPose();
    }

    private static void edge(PoseStack.Pose pose, VertexConsumer consumer, float x1, float y1, float z1, float x2, float y2, float z2,
            float nx, float ny, float nz, float[] rgba) {
        consumer.addVertex(pose, x1, y1, z1).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                .setNormal(pose, nx, ny, nz).setLineWidth(EDGE_WIDTH);
        consumer.addVertex(pose, x2, y2, z2).setColor(rgba[0], rgba[1], rgba[2], rgba[3])
                .setNormal(pose, nx, ny, nz).setLineWidth(EDGE_WIDTH);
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

