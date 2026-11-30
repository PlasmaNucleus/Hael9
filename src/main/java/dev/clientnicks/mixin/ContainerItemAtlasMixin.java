package dev.clientnicks.mixin;

import dev.clientnicks.ContainerSizes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(targets="net.minecraft.client.gui.render.GuiRenderer")
public abstract class ContainerItemAtlasMixin {
    // Cache the effective raster scale, so changing container zoom triggers vanilla's atlas invalidation.
    @ModifyVariable(method="getGuiScaleInvalidatingItemAtlasIfChanged",at=@At("STORE"),index=1,require=1)
    private int hael9$itemResolution(int windowGuiScale) { return ContainerSizes.itemRasterScale(windowGuiScale); }
}
