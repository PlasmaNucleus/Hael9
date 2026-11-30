package dev.clientnicks.mixin;

import dev.clientnicks.ContainerSizes;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.minecraft.client.gui.Hud")
public abstract class HotbarScaleMixin {
    private boolean hael9$pushed;
    private void hael9$push(GuiGraphicsExtractor graphics, float scale, float bottomOffset) {
        if (scale == 1 && bottomOffset == 0) return;
        Matrix3x2fStack pose = graphics.pose();
        float x = graphics.guiWidth()/2f;
        float y = graphics.guiHeight();
        pose.pushMatrix();
        pose.translate(x, y - bottomOffset);
        pose.scale(scale, scale);
        pose.translate(-x,-y);
        hael9$pushed = true;
    }
    private void hael9$pop(GuiGraphicsExtractor graphics) {
        if (hael9$pushed) { graphics.pose().popMatrix(); hael9$pushed = false; }
    }
    @Inject(method="extractHotbarAndDecorations",at=@At("HEAD"),require=1)
    private void hael9$hotbar(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        hael9$push(graphics, ContainerSizes.hotbar(), 0);
    }
    @Inject(method="extractHotbarAndDecorations",at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"),require=1)
    private void hael9$stats(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        hael9$pop(graphics);
        float stats = ContainerSizes.stats();
        hael9$push(graphics, stats, 22 * (ContainerSizes.hotbar() - stats));
    }
    @Inject(method="extractHotbarAndDecorations",at=@At("RETURN"),require=1)
    private void hael9$finish(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        hael9$pop(graphics);
    }
}
