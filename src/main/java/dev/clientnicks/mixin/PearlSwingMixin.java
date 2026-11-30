package dev.clientnicks.mixin;

import dev.clientnicks.SwingSuppressor;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EnderpearlItem.class})
public abstract class PearlSwingMixin {
    @Inject(method={"use"}, at=@At(value="HEAD"), require=0)
    private void hael9$pearl(Level level, Player player, InteractionHand interactionHand, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (VisualSettings.get("stopPearlSwing") && player == Minecraft.getInstance().player) {
            SwingSuppressor.mark();
        }
    }
}

