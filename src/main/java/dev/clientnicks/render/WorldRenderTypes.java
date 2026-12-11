package dev.clientnicks.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/**
 * Render types for Hael9's in-world overlays (Star Mob boxes and the Mage Beam line).
 * Boxes come in a depth-tested variant and an "x-ray" variant drawn through walls.
 */
public final class WorldRenderTypes {
    private static final ColorTargetState BLENDED = new ColorTargetState(BlendFunction.TRANSLUCENT);
    private static final DepthStencilState IGNORE_DEPTH = new DepthStencilState(CompareOp.ALWAYS_PASS, false);

    public static final RenderType BOX = type("box", false);
    public static final RenderType BOX_XRAY = type("box_xray", true);
    /** Lines drawn through walls, such as the Mage Beam. */
    public static final RenderType LINE_XRAY = RenderType.create("hael9_line_xray", RenderSetup.builder(RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("hael9", "world_line_xray"))
                    .withDepthStencilState(IGNORE_DEPTH)
                    .withColorTargetState(BLENDED)
                    .build())).createRenderSetup());

    /** Depth-tested lines, such as the Ender Pearl Trajectory. */
    public static final RenderType LINE = RenderType.create("hael9_line", RenderSetup.builder(RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("hael9", "world_line"))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .withColorTargetState(BLENDED)
                    .build())).createRenderSetup());

    private WorldRenderTypes() {
    }

    /** Boxes are drawn double-sided so they stay visible from inside. */
    private static RenderType type(String name, boolean xray) {
        var pipeline = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("hael9", "world_" + name))
                .withDepthStencilState(xray ? IGNORE_DEPTH : DepthStencilState.DEFAULT)
                .withColorTargetState(BLENDED)
                .withCull(false);
        var setup = RenderSetup.builder(RenderPipelines.register(pipeline.build()));
        if (!xray) {
            setup = setup.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING);
        }
        return RenderType.create("hael9_" + name, setup.createRenderSetup());
    }
}
