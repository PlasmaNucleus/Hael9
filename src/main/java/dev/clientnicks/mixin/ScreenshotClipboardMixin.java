package dev.clientnicks.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.clientnicks.ScreenshotClipboard;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Only screenshots that are saved to a file: the game also calls takeScreenshot for world icons. */
@Mixin(value={Screenshot.class})
public abstract class ScreenshotClipboardMixin {
    @ModifyArg(method={"grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"), index=2, require=0)
    private static Consumer<NativeImage> hael9$copyScreenshot(Consumer<NativeImage> consumer) {
        return nativeImage -> {
            ScreenshotClipboard.copy(nativeImage);
            consumer.accept(nativeImage);
        };
    }
}
