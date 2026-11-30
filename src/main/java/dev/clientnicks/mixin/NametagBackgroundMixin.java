package dev.clientnicks.mixin;

import dev.clientnicks.LevelSettings;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets={"net.minecraft.client.renderer.SubmitNodeCollection"})
public abstract class NametagBackgroundMixin {
    @Redirect(method={"submitNameTag"}, at=@At(value="INVOKE", target="Lnet/minecraft/util/ARGB;color(FI)I", ordinal=0))
    private int hael9$nametagBackground(float f, int n) {
        return LevelSettings.hideNametagBackground ? 0 : ARGB.color(f, n);
    }
}

