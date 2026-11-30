package dev.clientnicks;

import dev.clientnicks.Rainbow;

public final class RainbowCache {
    private static volatile int saturationCode = Integer.MIN_VALUE;
    private static volatile int[] palette;
    private static final int TABLE = 1000;

    private RainbowCache() {
    }

    private static synchronized int[] rebuild(int n) {
        if (palette != null && saturationCode == n) {
            return palette;
        }
        int[] nArray = new int[1000];
        float f = Math.max(0.0f, Math.min(1.0f, (float)n / 10000.0f));
        for (int i = 0; i < 1000; ++i) {
            float f2 = 1.0f - (float)i / 1000.0f;
            nArray[i] = Rainbow.hsbToRgb(f2, f, 1.0f) & 0xFFFFFF;
        }
        palette = nArray;
        saturationCode = n;
        return nArray;
    }

    public static int color(long l, double d, double d2, float f, int n) {
        int n2 = (int)Math.round(Math.max(0.0, Math.min(1.0, d2)) * 10000.0);
        int[] nArray = palette;
        if (nArray == null || n2 != saturationCode) {
            nArray = RainbowCache.rebuild(n2);
        }
        long l2 = (long)((double)l * d) - (long)(f * 15.0f) - (long)n * 100L;
        int n3 = (int)Math.floorMod(l2, 4000L) / 4;
        return nArray[n3];
    }
}

