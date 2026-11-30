package dev.clientnicks.mixin;

import dev.clientnicks.RarityAppearance;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Hud.class})
public abstract class RarityHotbarMixin {
    @Inject(method={"extractSlot"}, at=@At(value="HEAD"), require=0)
    private void hael9$RarityHotbarMixin(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, DeltaTracker deltaTracker, Player player, ItemStack itemStack, int n3, CallbackInfo callbackInfo) {
        RarityAppearance.hotbar(guiGraphicsExtractor, itemStack, n, n2);
    }
}

