package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.gui.screens.Screen")
public abstract class ContainerLayoutMixin {
    @ModifyVariable(method={"init(II)V","resize(II)V"}, at=@At("HEAD"), argsOnly=true, index=1, require=2)
    private int hael9$layoutWidth(int size) { return ContainerSizes.layout(this,size); }
    @ModifyVariable(method={"init(II)V","resize(II)V"}, at=@At("HEAD"), argsOnly=true, index=2, require=2)
    private int hael9$layoutHeight(int size) { return ContainerSizes.layout(this,size); }
}
