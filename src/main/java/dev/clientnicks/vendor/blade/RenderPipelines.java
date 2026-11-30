package dev.clientnicks.vendor.blade;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.resources.Identifier;

public class RenderPipelines {
    private static final DepthStencilState NO_DEPTH = new DepthStencilState(CompareOp.ALWAYS_PASS, false);
    private static final ColorTargetState TRANSLUCENT = new ColorTargetState(BlendFunction.TRANSLUCENT);
    public static final RenderPipeline FILLED = RenderPipelines.filled("filled-pipe", DepthStencilState.DEFAULT);
    public static final RenderPipeline FILLED_ESP = RenderPipelines.filled("filled-esp-pipe", NO_DEPTH);
    public static final RenderPipeline LINE = RenderPipelines.line("line-pipe", DepthStencilState.DEFAULT);
    public static final RenderPipeline LINE_ESP = RenderPipelines.line("line-esp-pipe", NO_DEPTH);

    private static RenderPipeline filled(String name, DepthStencilState depth) {
        return net.minecraft.client.renderer.RenderPipelines.register(RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.DEBUG_FILLED_SNIPPET).withLocation(Identifier.fromNamespaceAndPath("blade-addons", name)).withDepthStencilState(depth).withColorTargetState(TRANSLUCENT).withCull(false).build());
    }

    private static RenderPipeline line(String name, DepthStencilState depth) {
        return net.minecraft.client.renderer.RenderPipelines.register(RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.LINES_SNIPPET).withLocation(Identifier.fromNamespaceAndPath("blade-addons", name)).withDepthStencilState(depth).withColorTargetState(TRANSLUCENT).build());
    }
}

