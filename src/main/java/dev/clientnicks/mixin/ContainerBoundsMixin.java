package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.gui.GuiGraphicsExtractor")
public abstract class ContainerBoundsMixin {
    @Redirect(method="guiWidth()I",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/platform/Window;getGuiScaledWidth()I"),require=1)
    private int hael9$logicalWidth(com.mojang.blaze3d.platform.Window window) {return ContainerSizes.graphicsSize(window.getGuiScaledWidth());}
    @Redirect(method="guiHeight()I",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/platform/Window;getGuiScaledHeight()I"),require=1)
    private int hael9$logicalHeight(com.mojang.blaze3d.platform.Window window) {return ContainerSizes.graphicsSize(window.getGuiScaledHeight());}
}
