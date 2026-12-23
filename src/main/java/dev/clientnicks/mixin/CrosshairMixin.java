package dev.clientnicks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.clientnicks.VisualSettings;
import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Hud.class})
public abstract class CrosshairMixin {
    /** The crosshair would show through the see-through card of the Terminal Solver. */
    @Inject(method={"extractCrosshair"}, cancellable=true, at=@At("HEAD"))
    private void hael9$hideInTerminals(CallbackInfo callbackInfo) {
        if (TerminalSolver.showing()) {
            callbackInfo.cancel();
        }
    }

    @WrapOperation(method={"extractCrosshair"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
    private boolean hael9$thirdPersonCrosshair(CameraType cameraType, Operation<Boolean> operation) {
        return VisualSettings.get("thirdPersonCrosshair") || (Boolean)operation.call(new Object[]{cameraType}) != false;
    }

    @WrapOperation(method={"extractCrosshair"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal=0))
    private void hael9$centerCrosshair(GuiGraphicsExtractor guiGraphicsExtractor, RenderPipeline renderPipeline, Identifier identifier, int n, int n2, int n3, int n4, Operation<Void> operation) {
        if (VisualSettings.get("centeredCrosshair")) {
            Window window = Minecraft.getInstance().getWindow();
            n = (window.getGuiScaledWidth() - n3) / 2;
            n2 = (window.getGuiScaledHeight() - n4) / 2;
        }
        operation.call(new Object[]{guiGraphicsExtractor, renderPipeline, identifier, n, n2, n3, n4});
    }
}

