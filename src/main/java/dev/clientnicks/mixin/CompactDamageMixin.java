package dev.clientnicks.mixin;

import dev.clientnicks.ColoredDamageHelper;
import dev.clientnicks.DamageSplashHelper;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.renderer.entity.LivingEntityRenderer"})
public abstract class CompactDamageMixin {
    private static final Pattern VALUE = Pattern.compile("(?<![0-9])([0-9][0-9,]{3,})(?![0-9])");

    private static String format(String string) {
        if (string.length() > 60 || string.matches(".*[A-Za-z].*")) {
            return string;
        }
        Matcher matcher = VALUE.matcher(string);
        StringBuffer stringBuffer = new StringBuffer();
        boolean bl = false;
        while (matcher.find()) {
            try {
                String string2;
                double d;
                long l = Long.parseLong(matcher.group(1).replace(",", ""));
                if (l < 1000L) continue;
                d = l >= 1000000000L ? 1.0E9 : (l >= 1000000L ? 1000000.0 : 1000.0);
                String string3 = d >= 1.0E9 ? "B" : (d >= 1000000.0 ? "M" : "K");
                double d3 = (double)l / d;
                string2 = d3 >= 100.0 ? String.format(Locale.ROOT, "%.0f", d3) : (d3 >= 10.0 ? String.format(Locale.ROOT, "%.1f", d3) : String.format(Locale.ROOT, "%.2f", d3));
                if (string2.contains(".")) {
                    string2 = string2.replaceFirst("0+$", "").replaceFirst("\\.$", "");
                }
                matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(string2 + string3));
                bl = true;
            }
            catch (NumberFormatException numberFormatException) {}
        }
        matcher.appendTail(stringBuffer);
        return bl ? stringBuffer.toString() : string;
    }

    @Inject(method={"extractNameTags(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"}, at=@At(value="RETURN"), require=0)
    private void hael9$compact(LivingEntity livingEntity, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo callbackInfo) {
        DamageSplashHelper.apply(livingEntity, livingEntityRenderState);
        ColoredDamageHelper.apply(livingEntity, livingEntityRenderState);
    }
}

