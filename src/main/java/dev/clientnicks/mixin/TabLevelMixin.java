package dev.clientnicks.mixin;

import dev.clientnicks.LevelSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.gui.components.PlayerTabOverlay"})
public abstract class TabLevelMixin {
    @Inject(method={"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"}, at={@At(value="HEAD")})
    private void clientnicks$beginTab(GuiGraphicsExtractor guiGraphicsExtractor, int n, Scoreboard scoreboard, Objective objective, CallbackInfo callbackInfo) {
        LevelSettings.beginTab();
    }

    @Inject(method={"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"}, at={@At(value="RETURN")})
    private void clientnicks$endTab(GuiGraphicsExtractor guiGraphicsExtractor, int n, Scoreboard scoreboard, Objective objective, CallbackInfo callbackInfo) {
        LevelSettings.endContext();
    }
}

