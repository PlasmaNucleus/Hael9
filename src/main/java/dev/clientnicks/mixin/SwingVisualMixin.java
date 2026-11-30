package dev.clientnicks.mixin;

import dev.clientnicks.SwingSuppressor;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={FirstPersonHandsAndItemsRenderer.class})
public abstract class SwingVisualMixin {
    @ModifyVariable(method={"submitArmWithItem"}, at=@At(value="HEAD"), argsOnly=true, ordinal=2, require=0)
    private float hael9$skipArmSwing(float f) {
        return SwingSuppressor.suppressIncludingSword() ? 0.0f : f;
    }
}

