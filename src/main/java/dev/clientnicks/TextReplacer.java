package dev.clientnicks;

import dev.clientnicks.LevelSettings;
import dev.clientnicks.NickEntry;
import dev.clientnicks.NickManager;
import dev.clientnicks.Rainbow;
import dev.clientnicks.VisualSettings;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

public final class TextReplacer {
    public static boolean bypass;
    private static final int[] PALETTE;
    /** Text in this exact colour is redrawn every frame with the polychromatic-name rainbow (see {@link #chroma}). */
    private static final int CHROMA_MARKER = 0x55FFFE;
    /** Set once a {@link #chroma} component exists, so text is only scanned for the marker after that. */
    private static volatile boolean chromaUsed;

    private TextReplacer() {
    }

    public static FormattedCharSequence replace(FormattedCharSequence formattedCharSequence) {
        if (formattedCharSequence == null || formattedCharSequence instanceof Produced || TextReplacer.skip()) {
            return formattedCharSequence;
        }
        Buf buf = new Buf();
        formattedCharSequence.accept(buf);
        Buf buf2 = TextReplacer.transform(buf);
        return buf2 == null ? formattedCharSequence : new Seq(buf2);
    }

    public static FormattedText replace(FormattedText formattedText) {
        Component component;
        block3: {
            block2: {
                if (!(formattedText instanceof Component)) break block2;
                component = (Component)formattedText;
                if (!TextReplacer.skip()) break block3;
            }
            return formattedText;
        }
        Buf buf = new Buf();
        component.getVisualOrderText().accept(buf);
        Buf buf2 = TextReplacer.transform(buf);
        return buf2 == null ? formattedText : TextReplacer.toComponent(buf2);
    }

    public static String replace(String string) {
        if (string == null || string.isEmpty() || TextReplacer.skip()) {
            return string;
        }
        Buf buf = new Buf();
        string.codePoints().forEach(n -> buf.add(n, Style.EMPTY));
        Buf buf2 = TextReplacer.transform(buf);
        if (buf2 == null) {
            return string;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < buf2.n; ++i) {
            stringBuilder.appendCodePoint(buf2.cps[i]);
        }
        return stringBuilder.toString();
    }

    public static FormattedCharSequence preview(String string, String string2, boolean bl) {
        Buf buf = new Buf();
        string.codePoints().forEach(n -> buf.add(n, Style.EMPTY));
        Buf buf2 = new Buf();
        TextReplacer.emit(new NickEntry(string, string2, bl), buf, 0, buf.n, buf2);
        return new Seq(buf2);
    }

    /**
     * Text that animates exactly like a polychromatic nickname wherever it is drawn, chat included.
     * It is tagged with a marker colour that {@link #transform} swaps for the live rainbow each frame.
     */
    public static MutableComponent chroma(String string) {
        chromaUsed = true;
        return Component.literal(string).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(CHROMA_MARKER)));
    }

    private static boolean isChroma(Style style) {
        TextColor color = style == null ? null : style.getColor();
        return color != null && color.getValue() == CHROMA_MARKER;
    }

    public static FormattedCharSequence rainbowText(String string) {
        Buf buf = new Buf();
        string.codePoints().forEach(n -> buf.add(n, Style.EMPTY));
        Buf buf2 = new Buf();
        TextReplacer.applyRainbow(buf, buf2);
        return new Seq(buf2);
    }

    private static boolean skip() {
        if (!bypass && LevelSettings.shouldHideCurrent()) {
            return false;
        }
        if (bypass) {
            return true;
        }
        return VisualSettings.enabledEntries().length == 0 && !chromaUsed;
    }

    private static Buf transform(Buf buf) {
        boolean bl = LevelSettings.stripCurrentPrefix(buf);
        NickEntry[] nickEntryArray = VisualSettings.enabledEntries();
        Buf buf2 = null;
        int n = 0;
        while (n < buf.n) {
            if (chromaUsed && TextReplacer.isChroma(buf.st[n])) {
                int end = n;
                while (end < buf.n && TextReplacer.isChroma(buf.st[end])) {
                    ++end;
                }
                if (buf2 == null) {
                    buf2 = new Buf();
                    for (int i = 0; i < n; ++i) {
                        buf2.add(buf.cps[i], buf.st[i]);
                    }
                }
                Buf run = new Buf();
                for (int i = n; i < end; ++i) {
                    run.add(buf.cps[i], buf.st[i]);
                }
                TextReplacer.applyRainbow(run, buf2);
                n = end;
                continue;
            }
            NickEntry nickEntry = null;
            if (TextReplacer.isNameChar(buf.cps[n]) && (n == 0 || !TextReplacer.isNameChar(buf.cps[n - 1]))) {
                for (NickEntry nickEntry2 : nickEntryArray) {
                    int n2 = nickEntry2.lowerCps.length;
                    if (n + n2 > buf.n || n + n2 != buf.n && TextReplacer.isNameChar(buf.cps[n + n2]) || !TextReplacer.matches(buf.cps, n, nickEntry2.lowerCps)) continue;
                    nickEntry = nickEntry2;
                    break;
                }
            }
            if (nickEntry == null) {
                if (buf2 != null) {
                    buf2.add(buf.cps[n], buf.st[n]);
                }
                ++n;
                continue;
            }
            if (buf2 == null) {
                buf2 = new Buf();
                for (int i = 0; i < n; ++i) {
                    buf2.add(buf.cps[i], buf.st[i]);
                }
            }
            TextReplacer.emit(nickEntry, buf, n, nickEntry.lowerCps.length, buf2);
            n += nickEntry.lowerCps.length;
        }
        if (buf2 == null && bl) {
            buf2 = buf;
        }
        return buf2;
    }

    private static boolean matches(int[] nArray, int n, int[] nArray2) {
        for (int i = 0; i < nArray2.length; ++i) {
            if (Character.toLowerCase(nArray[n + i]) == nArray2[i]) continue;
            return false;
        }
        return true;
    }

    private static boolean isNameChar(int n) {
        return n >= 97 && n <= 122 || n >= 65 && n <= 90 || n >= 48 && n <= 57 || n == 95;
    }

    private static void emit(NickEntry nickEntry, Buf buf, int n, int n2, Buf buf2) {
        int n3;
        Buf buf3 = new Buf();
        if (nickEntry.nick.isEmpty()) {
            for (n3 = 0; n3 < n2; ++n3) {
                buf3.add(buf.cps[n + n3], buf.st[n + n3]);
            }
        } else {
            TextReplacer.parseNick(nickEntry.nick, buf.st[n], buf3);
        }
        if (nickEntry.rainbow & VisualSettings.polychromaticEnabled) {
            TextReplacer.applyRainbow(buf3, buf2);
        } else {
            for (n3 = 0; n3 < buf3.n; ++n3) {
                buf2.add(buf3.cps[n3], buf3.st[n3]);
            }
        }
    }

    private static void parseNick(String string, Style style, Buf buf) {
        Style style2 = style;
        int n = 0;
        while (n < string.length()) {
            int n2 = string.codePointAt(n);
            int n3 = Character.charCount(n2);
            if ((n2 == 38 || n2 == 167) && n + n3 < string.length()) {
                int n4;
                int n5 = Character.toLowerCase(string.codePointAt(n + n3));
                int n6 = n4 = n5 < 128 ? "0123456789abcdef".indexOf(n5) : -1;
                if (n4 >= 0) {
                    style2 = style.withColor(TextColor.fromRgb(PALETTE[n4])).withBold(false).withItalic(false);
                    n += n3 + 1;
                    continue;
                }
                if (n5 == 108) {
                    style2 = style2.withBold(true);
                    n += n3 + 1;
                    continue;
                }
                if (n5 == 111) {
                    style2 = style2.withItalic(true);
                    n += n3 + 1;
                    continue;
                }
                if (n5 == 114) {
                    style2 = style;
                    n += n3 + 1;
                    continue;
                }
                if (n5 == 107 || n5 == 109 || n5 == 110) {
                    n += n3 + 1;
                    continue;
                }
            }
            buf.add(n2, style2);
            n += n3;
        }
    }

    private static void applyRainbow(Buf buf, Buf buf2) {
        long l = System.currentTimeMillis();
        double d = NickManager.speed;
        double d2 = NickManager.saturation;
        float f = 0.0f;
        for (int i = 0; i < buf.n; ++i) {
            int n = Rainbow.color(l, d, d2, f, 0);
            buf2.add(buf.cps[i], buf.st[i].withColor(TextColor.fromRgb(n)));
            f += TextReplacer.glyphWidth(buf.cps[i]);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static float glyphWidth(int n) {
        boolean bl = bypass;
        bypass = true;
        try {
            float f = Minecraft.getInstance().font.width(new String(Character.toChars(n)));
            return f;
        }
        catch (Throwable throwable) {
            float f = 6.0f;
            return f;
        }
        finally {
            bypass = bl;
        }
    }

    private static Component toComponent(Buf buf) {
        MutableComponent mutableComponent = Component.empty();
        StringBuilder stringBuilder = new StringBuilder();
        Style style = null;
        for (int i = 0; i < buf.n; ++i) {
            Style style2 = buf.st[i];
            if (style != null && !((Object)style).equals(style2)) {
                mutableComponent.append(Component.literal(stringBuilder.toString()).withStyle(style));
                stringBuilder.setLength(0);
            }
            style = style2;
            stringBuilder.appendCodePoint(buf.cps[i]);
        }
        if (style != null) {
            mutableComponent.append(Component.literal(stringBuilder.toString()).withStyle(style));
        }
        return mutableComponent;
    }

    static {
        PALETTE = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    }

    public static Component stripLevelComponent(Component component) {
        if (component == null) {
            return null;
        }
        Buf buf = new Buf();
        component.getVisualOrderText().accept(buf);
        if (LevelSettings.removeLevelPrefix(buf)) {
            return TextReplacer.toComponent(buf);
        }
        return component;
    }

    private static interface Produced {
    }

    private static final class Buf
    implements FormattedCharSink {
        int[] cps = new int[64];
        Style[] st = new Style[64];
        int n;

        private Buf() {
        }

        void add(int n, Style style) {
            if (this.n == this.cps.length) {
                this.cps = Arrays.copyOf(this.cps, this.n * 2);
                this.st = Arrays.copyOf(this.st, this.n * 2);
            }
            this.cps[this.n] = n;
            this.st[this.n] = style;
            ++this.n;
        }

        @Override
        public boolean accept(int n, Style style, int n2) {
            this.add(n2, style);
            return true;
        }
    }

    private static final class Seq
    implements FormattedCharSequence,
    Produced {
        final int[] cps;
        final Style[] st;
        final int n;

        Seq(Buf buf) {
            this.cps = buf.cps;
            this.st = buf.st;
            this.n = buf.n;
        }

        @Override
        public boolean accept(FormattedCharSink formattedCharSink) {
            int n = 0;
            for (int i = 0; i < this.n; ++i) {
                if (!formattedCharSink.accept(n, this.st[i], this.cps[i])) {
                    return false;
                }
                n += Character.charCount(this.cps[i]);
            }
            return true;
        }
    }
}

