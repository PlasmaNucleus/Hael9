package dev.clientnicks.mixin;

import dev.clientnicks.HellstormTimer;
import dev.clientnicks.LbTimer;
import dev.clientnicks.RagAxe;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Hud.class})
public abstract class LbHudMixin {
    @Inject(method={"extractRenderState"}, at=@At(value="TAIL"), require=0)
    private void hael9$LbHudMixin(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
        HellstormTimer.draw(guiGraphicsExtractor);
        RagAxe.draw(guiGraphicsExtractor);
        LbTimer.draw(guiGraphicsExtractor);
    }
}

