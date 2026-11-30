package dev.clientnicks.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MouseHandler.class})
public abstract class CursorMixin {
    @Shadow
    private double xpos;
    @Shadow
    private double ypos;
    private double hael9$lastX;
    private double hael9$lastY;

    @Inject(method={"grabMouse"}, at=@At(value="FIELD", target="Lnet/minecraft/client/MouseHandler;xpos:D", ordinal=0, opcode=181), require=0)
    private void hael9$cache(CallbackInfo callbackInfo) {
        this.hael9$lastX = this.xpos;
        this.hael9$lastY = this.ypos;
    }

    @Inject(method={"releaseMouse"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/Minecraft;getWindow()Lcom/mojang/blaze3d/platform/Window;"), require=0)
    private void hael9$restore(CallbackInfo callbackInfo) {
        if (!VisualSettings.get("noCursorReset")) {
            return;
        }
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gui.screen() instanceof AbstractContainerScreen) {
                InputConstants.releaseMouse(minecraft.getWindow(), this.hael9$lastX, this.hael9$lastY);
                this.xpos = this.hael9$lastX;
                this.ypos = this.hael9$lastY;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

