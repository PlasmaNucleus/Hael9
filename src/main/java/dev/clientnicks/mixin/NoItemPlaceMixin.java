package dev.clientnicks.mixin;

import dev.clientnicks.BlockPlaceSafety;
import dev.clientnicks.VisualSettings;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={BlockItem.class})
public abstract class NoItemPlaceMixin {
    @Inject(method={"place"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$dontPlace(BlockPlaceContext blockPlaceContext, CallbackInfoReturnable<InteractionResult> callbackInfoReturnable) {
        if (BlockPlaceSafety.allowHeadPlaceOnHypixel()) {
            return;
        }
        if (VisualSettings.get("noItemPlace") && blockPlaceContext.getItemInHand().is(Items.PLAYER_HEAD)) {
            callbackInfoReturnable.setReturnValue(InteractionResult.FAIL);
        }
    }
}

