package dev.clientnicks;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

/**
 * Collects many small rectangles, in real pixels, and draws them as one element. The game compares
 * every element it is given with the earlier ones, so thousands of separate rectangles are slow.
 */
public final class ShapeBatch implements PixelShapes.Canvas, GuiElementRenderState {
    /** Numbers kept per rectangle: x0, y0, x1, y1 and the colour. */
    private static final int STRIDE = 5;

    private final GuiGraphicsExtractor graphics;
    private final Matrix3x2f pose;
    private int[] data = new int[STRIDE * 512];
    private int size;
    private int left = Integer.MAX_VALUE;
    private int top = Integer.MAX_VALUE;
    private int right = Integer.MIN_VALUE;
    private int bottom = Integer.MIN_VALUE;

    /** {@code scale} is real pixels per GUI pixel, from {@link PixelShapes#scale()}. */
    public ShapeBatch(GuiGraphicsExtractor graphics, int scale) {
        this.graphics = graphics;
        this.pose = new Matrix3x2f(graphics.pose()).scale(1f / scale, 1f / scale);
    }

    @Override
    public void fill(int x0, int y0, int x1, int y1, int color) {
        if (size == data.length) {
            data = Arrays.copyOf(data, size * 2);
        }
        data[size++] = x0;
        data[size++] = y0;
        data[size++] = x1;
        data[size++] = y1;
        data[size++] = color;
        left = Math.min(left, x0);
        top = Math.min(top, y0);
        right = Math.max(right, x1);
        bottom = Math.max(bottom, y1);
    }

    /** Draws everything collected so far. Text drawn after this goes on top of it. */
    public void draw() {
        if (size > 0) {
            graphics.guiRenderState.addGuiElement(this);
        }
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        for (int i = 0; i < size; i += STRIDE) {
            int x0 = data[i];
            int y0 = data[i + 1];
            int x1 = data[i + 2];
            int y1 = data[i + 3];
            int color = data[i + 4];
            consumer.addVertexWith2DPose(pose, x0, y0).setColor(color);
            consumer.addVertexWith2DPose(pose, x0, y1).setColor(color);
            consumer.addVertexWith2DPose(pose, x1, y1).setColor(color);
            consumer.addVertexWith2DPose(pose, x1, y0).setColor(color);
        }
    }

    @Override
    public RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }

    @Override
    public ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public ScreenRectangle bounds() {
        return new ScreenRectangle(left, top, right - left, bottom - top).transformMaxBounds(pose);
    }
}
