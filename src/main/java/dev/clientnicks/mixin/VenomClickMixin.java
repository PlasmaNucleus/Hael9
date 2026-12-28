package dev.clientnicks.mixin;

import dev.clientnicks.ArchCrit;
import dev.clientnicks.VenomStacks;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells Venom Stacks about every left click in the world, and Arch Crit about left and right clicks. */
@Mixin(Minecraft.class)
public abstract class VenomClickMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), require = 0)
    private void hael9$venomClick(CallbackInfoReturnable<Boolean> cir) {
        VenomStacks.onClick();
        ArchCrit.onClick();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), require = 0)
    private void hael9$archCritClick(CallbackInfo ci) {
        ArchCrit.onClick();
    }
}
