package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LocalPlayer.class})
public abstract class AutoSprintMixin {
    private boolean hael9$heldSprint;

    @Inject(method={"aiStep"}, at=@At(value="TAIL"), require=0)
    private void hael9$autoSprint(CallbackInfo callbackInfo) {
        boolean bl;
        LocalPlayer localPlayer = (LocalPlayer)((Object)this);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }
        Options options = minecraft.options;
        boolean bl2 = bl = VisualSettings.get("autoSprint") && options.keyUp.isDown() && !localPlayer.isShiftKeyDown() && !localPlayer.isInWater();
        if (bl) {
            if (!options.keySprint.isDown()) {
                options.keySprint.setDown(true);
            }
            this.hael9$heldSprint = true;
        } else if (this.hael9$heldSprint) {
            options.keySprint.setDown(false);
            this.hael9$heldSprint = false;
        }
    }
}

