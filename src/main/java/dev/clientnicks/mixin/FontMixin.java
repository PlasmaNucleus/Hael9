package dev.clientnicks.mixin;

import dev.clientnicks.TextReplacer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={Font.class})
public class FontMixin {
    @ModifyVariable(method={"prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"}, at=@At(value="HEAD"), argsOnly=true)
    private FormattedCharSequence clientnicks$draw(FormattedCharSequence formattedCharSequence) {
        return TextReplacer.replace(formattedCharSequence);
    }

    @ModifyVariable(method={"width(Lnet/minecraft/util/FormattedCharSequence;)I"}, at=@At(value="HEAD"), argsOnly=true)
    private FormattedCharSequence clientnicks$widthSeq(FormattedCharSequence formattedCharSequence) {
        return TextReplacer.replace(formattedCharSequence);
    }

    @ModifyVariable(method={"width(Lnet/minecraft/network/chat/FormattedText;)I"}, at=@At(value="HEAD"), argsOnly=true)
    private FormattedText clientnicks$widthText(FormattedText formattedText) {
        return TextReplacer.replace(formattedText);
    }

    @ModifyVariable(method={"width(Ljava/lang/String;)I"}, at=@At(value="HEAD"), argsOnly=true)
    private String clientnicks$widthString(String string) {
        return TextReplacer.replace(string);
    }
}

