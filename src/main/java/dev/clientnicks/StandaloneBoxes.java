package dev.clientnicks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.clientnicks.render.WorldRenderTypes;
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

