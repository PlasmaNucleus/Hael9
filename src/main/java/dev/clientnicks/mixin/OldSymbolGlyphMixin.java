package dev.clientnicks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.clientnicks.OldSymbolMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={Font.class})
public abstract class OldSymbolGlyphMixin {
    @WrapOperation(method={"getGlyph"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/GlyphSource;getGlyph(I)Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;"))
    private BakedGlyph hael9$oldSymbol(GlyphSource glyphSource, int n, Operation<BakedGlyph> operation) {
        return (BakedGlyph)operation.call(new Object[]{glyphSource, OldSymbolMap.replace(n)});
    }
}

