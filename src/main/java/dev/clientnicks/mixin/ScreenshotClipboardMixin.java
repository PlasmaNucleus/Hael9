package dev.clientnicks.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.clientnicks.ScreenshotClipboard;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={Screenshot.class})
public abstract class ScreenshotClipboardMixin {
    @ModifyVariable(method={"takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private static Consumer<NativeImage> hael9$copyScreenshot(Consumer<NativeImage> consumer) {
        return nativeImage -> {
            ScreenshotClipboard.copy(nativeImage);
            consumer.accept((NativeImage)nativeImage);
        };
    }
}

