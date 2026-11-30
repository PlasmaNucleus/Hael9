package dev.clientnicks.mixin;

import com.mojang.renderpearl.api.textures.FilterMode;
import dev.clientnicks.ContainerTextPose;
import net.minecraft.client.renderer.state.gui.GlyphRenderState;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GlyphRenderState.class)
public abstract class ContainerGlyphMixin {
    @Shadow public abstract Matrix3x2fc pose();

    @Redirect(method="textureSetup", at=@At(value="FIELD",
            target="Lcom/mojang/renderpearl/api/textures/FilterMode;NEAREST:Lcom/mojang/renderpearl/api/textures/FilterMode;"), require=1)
    private FilterMode hael9$glyphFilter() {
        return pose() instanceof ContainerTextPose ? FilterMode.LINEAR : FilterMode.NEAREST;
    }
}
