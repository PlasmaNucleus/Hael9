package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.gui.Gui")
public abstract class ContainerRenderMixin {
    @Redirect(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),require=1)
    private void hael9$drawScreen(net.minecraft.client.gui.screens.Screen screen,net.minecraft.client.gui.GuiGraphicsExtractor graphics,int x,int y,float partial) {
        ContainerSizes.render(screen,graphics,x,y,partial);
    }
}
