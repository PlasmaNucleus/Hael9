package dev.clientnicks.mixin;

import dev.clientnicks.VisualSettings;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RecipeBookComponent.class})
public abstract class RecipeBookHideMixin {
    @Inject(method={"isVisible"}, at=@At(value="HEAD"), cancellable=true, require=0)
    private void hael9$recipeBookVisible(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (VisualSettings.get("recipeBook")) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }
}

