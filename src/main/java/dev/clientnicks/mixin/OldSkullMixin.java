package dev.clientnicks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.clientnicks.OldSkulls;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Every skull item gets its size and place here, whether it is in a slot or in a hand. */
@Mixin(SpecialModelWrapper.class)
public abstract class OldSkullMixin {
    @Shadow @Final private SpecialModelRenderer<?> specialRenderer;

    @WrapOperation(method = "update", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ModelRenderProperties;applyToLayer(Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;Lnet/minecraft/world/item/ItemDisplayContext;)V"))
    private void hael9$oldSkull(ModelRenderProperties properties, ItemStackRenderState.LayerRenderState layer, ItemDisplayContext context,
                                Operation<Void> original, @Local(argsOnly = true) ItemStackRenderState state,
                                @Local(argsOnly = true) ItemOwner holder) {
        original.call(properties, layer, context);
        ItemTransform place = OldSkulls.place(specialRenderer, context, holder);
        if (place != null) {
            layer.setItemTransform(place);
            // Slots reuse the last picture of an item with the same identity, which would be the big skull.
            state.appendModelIdentityElement(place);
        }
    }
}
