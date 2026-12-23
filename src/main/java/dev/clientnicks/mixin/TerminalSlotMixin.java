package dev.clientnicks.mixin;

import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells {@link TerminalSolver} about each slot the server sends, also when the item in it stays the same. */
@Mixin(AbstractContainerMenu.class)
public abstract class TerminalSlotMixin {
    @Inject(method = "setItem", at = @At("TAIL"), require = 0)
    private void hael9$terminalSlot(int slot, int stateId, ItemStack stack, CallbackInfo ci) {
        TerminalSolver.slotSet((AbstractContainerMenu) (Object) this, slot);
    }
}
