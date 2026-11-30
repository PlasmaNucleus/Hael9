package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ItemCooldowns.class})
public abstract class CooldownMixin {
    @Inject(method={"getCooldownPercent"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$hideCooldown(ItemStack itemStack, float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if (VisualSettings.get("hideCooldowns")) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(0.0f));
        }
    }
}

