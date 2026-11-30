package dev.clientnicks.mixin;

import dev.clientnicks.RenderOptimizerHelper;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ParticleEngine.class})
public abstract class ParticleOptimizerMixin {
    @Inject(method={"add"}, at=@At(value="HEAD"), require=0)
    private void hael9$ParticleOptimizerMixin(Particle particle, CallbackInfo callbackInfo) {
        RenderOptimizerHelper.particle(particle, callbackInfo);
    }
}

