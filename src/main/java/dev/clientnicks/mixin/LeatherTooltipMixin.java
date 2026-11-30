package dev.clientnicks.mixin;

import dev.clientnicks.LeatherTooltip;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ItemStack.class})
public abstract class LeatherTooltipMixin {
    @Inject(method={"getTooltipLines"}, at=@At(value="RETURN"), require=0, cancellable=true)
    private void hael9$LeatherTooltipMixin(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(LeatherTooltip.add(this, (List)callbackInfoReturnable.getReturnValue()));
    }
}

