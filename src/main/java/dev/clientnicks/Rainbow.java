package dev.clientnicks;

import dev.clientnicks.RainbowCache;

public final class Rainbow {
    public static final long CYCLE_MS = 4000L;

    private Rainbow() {
    }

    public static int color(long l, double d, double d2, float f, int n) {
        return RainbowCache.color(l, d, d2, f, n);
    }

    public static int hsbToRgb(float f, float f2, float f3) {
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        if (f2 == 0.0f) {
            n2 = n3 = (int)(f3 * 255.0f + 0.5f);
            n = n3;
        } else {
            float f4 = (f - (float)Math.floor(f)) * 6.0f;
            float f5 = f4 - (float)Math.floor(f4);
            float f6 = f3 * (1.0f - f2);
            float f7 = f3 * (1.0f - f2 * f5);
            float f8 = f3 * (1.0f - f2 * (1.0f - f5));
            switch ((int)f4) {
                case 0: {
                    n = Rainbow.c(f3);
                    n2 = Rainbow.c(f8);
                    n3 = Rainbow.c(f6);
                    break;
                }
                case 1: {
                    n = Rainbow.c(f7);
                    n2 = Rainbow.c(f3);
                    n3 = Rainbow.c(f6);
                    break;
                }
                case 2: {
                    n = Rainbow.c(f6);
                    n2 = Rainbow.c(f3);
                    n3 = Rainbow.c(f8);
                    break;
                }
                case 3: {
                    n = Rainbow.c(f6);
                    n2 = Rainbow.c(f7);
                    n3 = Rainbow.c(f3);
                    break;
                }
                case 4: {
                    n = Rainbow.c(f8);
                    n2 = Rainbow.c(f6);
                    n3 = Rainbow.c(f3);
                    break;
                }
                case 5: {
                    n = Rainbow.c(f3);
                    n2 = Rainbow.c(f6);
                    n3 = Rainbow.c(f7);
                    break;
                }
            }
        }
        return 0xFF000000 | n << 16 | n2 << 8 | n3;
    }

    private static int c(float f) {
        return (int)(f * 255.0f + 0.5f);
    }
}

