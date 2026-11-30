package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.renderer.item.ItemModelResolver")
public abstract class LegacyAxeModelMixin {
    @ModifyVariable(method="appendItemLayers",at=@At("STORE"),index=7,require=1)
    private net.minecraft.resources.Identifier hael9$axeModel(net.minecraft.resources.Identifier original,
            net.minecraft.client.renderer.item.ItemStackRenderState renderState, net.minecraft.world.item.ItemStack stack,
            net.minecraft.world.item.ItemDisplayContext context, net.minecraft.world.level.Level level,
            net.minecraft.world.entity.ItemOwner owner, int seed) {
        return LegacyAxes.model(original,stack);
    }
}
