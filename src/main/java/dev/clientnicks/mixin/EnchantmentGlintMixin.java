package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ItemStack.class})
public abstract class EnchantmentGlintMixin {
    @Inject(method={"hasFoil"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$disableEnchantmentGlint(CallbackInfoReturnable callbackInfoReturnable) {
        if (VisualSettings.get("disableEnchantmentGlint")) {
            callbackInfoReturnable.setReturnValue(Boolean.FALSE);
        }
    }
}

