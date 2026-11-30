package dev.clientnicks;

import dev.clientnicks.VisualOnlyPlacement;

public final class SwingSuppressor {
    private static volatile long stopUntil;

    private SwingSuppressor() {
    }

    public static void mark() {
        stopUntil = System.nanoTime() + 250000000L;
    }

    public static boolean suppress() {
        return System.nanoTime() < stopUntil;
    }

    public static boolean suppressIncludingSword() {
        return VisualOnlyPlacement.skipAnyFirstPersonSwing();
    }
}

