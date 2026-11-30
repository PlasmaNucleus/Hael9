package dev.clientnicks.mixin;

import dev.clientnicks.HellstormTimer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.Minecraft"})
public abstract class HellstormUseMixin {
    @ModifyVariable(method={"startUseItem()V"}, require=1, index=5, at=@At(value="STORE"))
    private ItemStack hael9$hellstormUse(ItemStack itemStack) {
        HellstormTimer.onUse(itemStack);
        return itemStack;
    }

    @Inject(method={"clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V"}, require=1, at={@At(value="HEAD")})
    private void hael9$hellstormResetclearClientLevel(CallbackInfo callbackInfo) {
        HellstormTimer.reset();
    }

    @Inject(method={"setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V"}, require=1, at={@At(value="HEAD")})
    private void hael9$hellstormResetsetLevel(CallbackInfo callbackInfo) {
        HellstormTimer.reset();
    }
}

