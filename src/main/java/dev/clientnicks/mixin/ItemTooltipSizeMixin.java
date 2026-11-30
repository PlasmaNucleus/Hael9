package dev.clientnicks.mixin;

import dev.clientnicks.ContainerSizes;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class ItemTooltipSizeMixin {
    @Unique private static final String ITEM_LINES = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V";
    @Unique private static final String POSITIONED_ITEM = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;)V";

    @Shadow private Runnable deferredTooltip;
    @Unique private Runnable hael9$priorTooltip;
    @Unique private Runnable hael9$itemTooltip;

    @Inject(method={ITEM_LINES, POSITIONED_ITEM}, at=@At("HEAD"), require=2)
    private void hael9$beforeItem(CallbackInfo ci) {
        hael9$priorTooltip = deferredTooltip;
    }

    @Inject(method={ITEM_LINES, POSITIONED_ITEM}, at=@At("RETURN"), require=2)
    private void hael9$afterItem(CallbackInfo ci) {
        // Empty or lower-priority item requests can leave another tooltip scheduled.
        if (deferredTooltip != hael9$priorTooltip) hael9$itemTooltip = deferredTooltip;
        hael9$priorTooltip = null;
    }

    @Redirect(method="lambda$setTooltipForNextFrameInternal$0", at=@At(value="INVOKE",
            target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Z)V"), require=1)
    private void hael9$drawTooltip(GuiGraphicsExtractor graphics, Font font, List<ClientTooltipComponent> lines,
            int x, int y, ClientTooltipPositioner positioner, Identifier style, boolean titleGap) {
        boolean item = deferredTooltip != null && deferredTooltip == hael9$itemTooltip;
        hael9$itemTooltip = null;
        if (item) ContainerSizes.drawItemTooltip(graphics, font, lines, x, y, positioner, style, titleGap);
        else graphics.tooltip(font, lines, x, y, positioner, style, titleGap);
    }
}
