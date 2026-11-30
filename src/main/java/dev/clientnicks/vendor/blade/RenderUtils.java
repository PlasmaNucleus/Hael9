package dev.clientnicks.vendor.blade;

import blade.addon.features.highlight.MobHighlight;
import blade.addon.utils.Constants;
import blade.addon.utils.config.values.ExtraOptions;
import blade.addon.utils.config.values.Floor7;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import config.practical.hud.HUDComponent;
import dev.clientnicks.vendor.blade.RenderLayers;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public class RenderUtils {
    private static final float TEXT_SCALE = 0.025f;
    private static final float LINE_WIDTH = 2.0f;

    public static float[] toFloats(int argb) {
        float r = (float)(argb >> 16 & 0xFF) / 255.0f;
        float g = (float)(argb >> 8 & 0xFF) / 255.0f;
        float b = (float)(argb & 0xFF) / 255.0f;
        float a = (float)(argb >> 24 & 0xFF) / 255.0f;
        return new float[]{r, g, b, a};
    }

    public static int getStatusColor(int minGreen, int minOrange, int value) {
        return value >= minGreen ? -11141291 : (value >= minOrange ? -22016 : -43691);
    }

    public static void drawText(GuiGraphicsExtractor graphics, HUDComponent component, Component text, int color) {
        Font textRenderer = Minecraft.getInstance().font;
        graphics.text(textRenderer, text, component.getScaledX(), component.getScaledY(), color, true);
    }

    public static void drawCenteredText(GuiGraphicsExtractor graphics, Font textRenderer, Component text, int x, int y, int maxWidth, int color) {
        if (textRenderer == null) {
            return;
        }
        int centered = (maxWidth - textRenderer.width(text)) / 2;
        graphics.text(textRenderer, text, x + centered, y, color, true);
    }

    public static void drawCenteredText(GuiGraphicsExtractor graphics, HUDComponent component, Component text) {
        Font textRenderer = Minecraft.getInstance().font;
        RenderUtils.drawCenteredText(graphics, textRenderer, text, component.getScaledX(), component.getScaledY(), component.getWidth(), -1);
    }

    public static void drawCenteredText(GuiGraphicsExtractor graphics, HUDComponent component, Component text, int color) {
        Font textRenderer = Minecraft.getInstance().font;
        RenderUtils.drawCenteredText(graphics, textRenderer, text, component.getScaledX(), component.getScaledY(), component.getWidth(), color);
    }

    public static void drawTimer(HUDComponent component, GuiGraphicsExtractor graphics, int tick, int color) {
        double num = (double)tick * 0.05;
        RenderUtils.drawTimer(component, graphics, num, color);
    }

    public static void drawTimer(HUDComponent component, GuiGraphicsExtractor graphics, double num, int color) {
        int x = component.getScaledX();
        int y = component.getScaledY();
        RenderUtils.drawCenteredText(graphics, Minecraft.getInstance().font, Component.literal(Constants.DECIMAL_FORMAT.format(num)), x, y, component.getWidth(), color);
    }

    public static void drawPrefixedTimer(HUDComponent component, GuiGraphicsExtractor graphics, String prefix, int num) {
        RenderUtils.drawPrefixedText(component, graphics, prefix, Constants.DECIMAL_FORMAT.format((double)num * 0.05) + "s");
    }

    public static void drawPrefixedTimer(HUDComponent component, GuiGraphicsExtractor graphics, String prefix, double num) {
        RenderUtils.drawPrefixedText(component, graphics, prefix, Constants.DECIMAL_FORMAT.format(num) + "s");
    }

    public static void drawPrefixedText(HUDComponent component, GuiGraphicsExtractor graphics, String prefix, String text) {
        Font textRenderer = Minecraft.getInstance().font;
        MutableComponent drawnText = Component.literal(prefix + ": ").withColor(ExtraOptions.timerPrefixColor).append(Component.literal(text).withColor(-1));
        graphics.text(textRenderer, drawnText, component.getScaledX(), component.getScaledY(), -1, true);
    }

    private static PoseStack cameraRelativePose(LevelRenderContext context, double x, double y, double z) {
        Vec3 camera = context.levelState().cameraRenderState.pos;
        PoseStack stack = context.poseStack();
        stack.pushPose();
        stack.translate(x - camera.x, y - camera.y, z - camera.z);
        return stack;
    }

    public static void renderText(LevelRenderContext context, Component text, double x, double y, double z, float scale) {
        PoseStack stack = RenderUtils.cameraRelativePose(context, x, y, z);
        stack.rotate((Quaternionfc)context.levelState().cameraRenderState.orientation);
        stack.scale(0.025f * scale, -0.025f * scale, 0.025f * scale);
        float halfWidth = (float)Minecraft.getInstance().font.width(text) / 2.0f;
        context.submitNodeCollector().submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new TextFeatureRenderer.Submit((Matrix4fc)new Matrix4f((Matrix4fc)stack.last().pose()), Font.DisplayMode.SEE_THROUGH, 0xF000F0, new TextFeatureRenderer.Content.Text(-halfWidth, 0.0f, text.getVisualOrderText(), true, -1, 0, 0)));
        stack.popPose();
    }

    public static void renderText(LevelRenderContext context, Component text, Vec3 pos, float scale) {
        RenderUtils.renderText(context, text, pos.x, pos.y, pos.z, scale);
    }

    private static void renderLine(Matrix4f matrix, VertexConsumer consumer, Vec3 start, Vec3 direction, float r, float g, float b, float a) {
        consumer.addVertex((Matrix4fc)matrix, (float)start.x, (float)start.y, (float)start.z).setColor(r, g, b, a).setLineWidth(2.0f).setNormal((float)direction.x, (float)direction.y, (float)direction.z);
        consumer.addVertex((Matrix4fc)matrix, (float)(start.x + direction.x), (float)(start.y + direction.y), (float)(start.z + direction.z)).setColor(r, g, b, a).setLineWidth(2.0f).setNormal((float)direction.x, (float)direction.y, (float)direction.z);
    }

    public static void renderLineTo(LevelRenderContext context, double x, double y, double z, int color) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Vec3 playerPos = player.getPosition(context.levelState().worldPartialTicks);
        Vec3 startPos = playerPos.add(player.getForward().add(0.0, player.getEyeHeight(), 0.0));
        Vec3 direction = new Vec3(x, y, z).subtract(startPos);
        float[] colors = RenderUtils.toFloats(color);
        PoseStack stack = RenderUtils.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, RenderLayers.LINE, (pose, consumer) -> RenderUtils.renderLine(pose.pose(), consumer, startPos, direction, colors[0], colors[1], colors[2], colors[3]));
        stack.popPose();
    }

    public static void renderLineTo(LevelRenderContext context, Vec3 pos, int color) {
        RenderUtils.renderLineTo(context, pos.x, pos.y, pos.z, color);
    }

    public static String formatNumber(float num) {
        if (Floor7.capitalizeHealthNumbers) {
            if ((double)num >= 1.0E9) {
                return String.format("%.1fB", (double)num / 1.0E9);
            }
            if ((double)num >= 1000000.0) {
                return String.format("%.1fM", (double)num / 1000000.0);
            }
            if ((double)num >= 1000.0) {
                return String.format("%.1fK", (double)num / 1000.0);
            }
        } else {
            if ((double)num >= 1.0E9) {
                return String.format("%.1fb", (double)num / 1.0E9);
            }
            if ((double)num >= 1000000.0) {
                return String.format("%.1fm", (double)num / 1000000.0);
            }
            if ((double)num >= 1000.0) {
                return String.format("%.1fk", (double)num / 1000.0);
            }
        }
        return "" + num;
    }

    public static void drawFilledBox(LevelRenderContext context, AABB box, float[] rgba) {
        RenderUtils.drawFilledBox(context, box, rgba, false);
    }

    public static void drawFilledBox(LevelRenderContext context, AABB box, float[] rgba, boolean throughWalls) {
        if (rgba[3] == 0.0f) {
            return;
        }
        PoseStack stack = RenderUtils.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, throughWalls ? RenderLayers.FILLED_ESP : RenderLayers.FILLED, (pose, consumer) -> RenderUtils.fillBox(pose.pose(), consumer, box, rgba));
        stack.popPose();
    }

    public static void drawOutlinedBox(LevelRenderContext context, AABB box, float[] rgba) {
        RenderUtils.drawOutlinedBox(context, box, rgba, false);
    }

    public static void drawOutlinedBox(LevelRenderContext context, AABB box, float[] rgba, boolean throughWalls) {
        if (rgba[3] == 0.0f) {
            return;
        }
        PoseStack stack = RenderUtils.cameraRelativePose(context, 0.0, 0.0, 0.0);
        context.submitNodeCollector().submitCustomGeometry(stack, throughWalls ? RenderLayers.LINE_ESP : RenderLayers.LINE, (pose, consumer) -> RenderUtils.outlineBox(pose.pose(), consumer, box, rgba, MobHighlight.outlineWidth));
        stack.popPose();
    }

    private static void quad(Matrix4f matrix, VertexConsumer consumer, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, float r, float g, float b, float a) {
        consumer.addVertex((Matrix4fc)matrix, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x3, (float)y3, (float)z3).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex((Matrix4fc)matrix, (float)x4, (float)y4, (float)z4).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f);
    }

    private static void verticalLine(Matrix4f matrix, VertexConsumer consumer, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a, float width) {
        consumer.addVertex((Matrix4fc)matrix, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(width);
        consumer.addVertex((Matrix4fc)matrix, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(width);
        consumer.addVertex((Matrix4fc)matrix, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(width);
        consumer.addVertex((Matrix4fc)matrix, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(width);
    }

    private static void horizontalLine(Matrix4f matrix, VertexConsumer consumer, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a, float width) {
        consumer.addVertex((Matrix4fc)matrix, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(width);
        consumer.addVertex((Matrix4fc)matrix, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(width);
    }

    private static void outlineBox(Matrix4f matrix, VertexConsumer consumer, AABB box, float[] rgba, float width) {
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
        RenderUtils.horizontalLine(matrix, consumer, minX, minY, minZ, minX, maxY, minZ, r, g, b, a, width);
        RenderUtils.horizontalLine(matrix, consumer, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a, width);
        RenderUtils.horizontalLine(matrix, consumer, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a, width);
        RenderUtils.horizontalLine(matrix, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, minX, minY, minZ, maxX, minY, minZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a, width);
        RenderUtils.verticalLine(matrix, consumer, minX, minY, maxZ, minX, minY, minZ, r, g, b, a, width);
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
        RenderUtils.quad(matrix, consumer, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);
        RenderUtils.quad(matrix, consumer, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
        RenderUtils.quad(matrix, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, r, g, b, a);
        RenderUtils.quad(matrix, consumer, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, a);
        RenderUtils.quad(matrix, consumer, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
        RenderUtils.quad(matrix, consumer, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
    }

    public static void renderFilledBlock(AABB box, int argb) {
        Gizmos.cuboid(box, GizmoStyle.fill(argb));
    }
}

