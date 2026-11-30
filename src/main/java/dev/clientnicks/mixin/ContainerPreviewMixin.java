package dev.clientnicks.mixin;

import dev.clientnicks.ContainerSizes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(targets="net.minecraft.client.gui.screens.inventory.InventoryScreen")
public abstract class ContainerPreviewMixin {
    @ModifyArgs(method="extractEntityInInventoryFollowsMouse",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIII)V"),require=1)
    private static void hael9$scalePlayerViewport(Args args) {
        float scale = ContainerSizes.previewScale();
        if (scale == 1) return;
        args.set(1, (Float)args.get(1) * scale);
        for (int i = 5; i <= 8; i++) args.set(i, Math.round((Integer)args.get(i) * scale));
    }
}
