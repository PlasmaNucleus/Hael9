package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.MouseHandler")
public abstract class ContainerMouseMixin {
    @ModifyVariable(method={"getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D","getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D"},at=@At("HEAD"),argsOnly=true,index=1,require=2)
    private static double hael9$mousePosition(double coordinate) { return ContainerSizes.mouse(coordinate); }
}
