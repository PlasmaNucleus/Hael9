package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={Lightmap.class})
public abstract class FullbrightMixin {
    private static final Vector3fc WHITE = new Vector3f(1.0f, 1.0f, 1.0f);
    private static volatile boolean last;

    @ModifyVariable(method={"render"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private LightmapRenderState hael9$brighten(LightmapRenderState lightmapRenderState) {
        boolean bl = VisualSettings.get("fullbright");
        if (bl != last) {
            lightmapRenderState.needsUpdate = true;
            last = bl;
        }
        if (!bl) {
            return lightmapRenderState;
        }
        lightmapRenderState.skyFactor = 1.0f;
        lightmapRenderState.blockFactor = 1.0f;
        lightmapRenderState.nightVisionEffectIntensity = 0.0f;
        lightmapRenderState.darknessEffectScale = 0.0f;
        lightmapRenderState.bossOverlayWorldDarkening = 0.0f;
        lightmapRenderState.brightness = 1.0f;
        lightmapRenderState.blockLightTint = WHITE;
        lightmapRenderState.skyLightColor = WHITE;
        lightmapRenderState.ambientColor = WHITE;
        lightmapRenderState.nightVisionColor = WHITE;
        return lightmapRenderState;
    }
}

