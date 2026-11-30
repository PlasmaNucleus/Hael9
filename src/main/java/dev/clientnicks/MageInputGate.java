package dev.clientnicks;

public final class MageInputGate {
    private static volatile long lastAttackMillis = Long.MIN_VALUE;
    private static volatile long lastUseMillis = Long.MIN_VALUE;
    private static volatile boolean attackHeld;
    private static volatile boolean useHeld;

    private MageInputGate() {
    }

    public static void mouse(int n, int n2) {
        long l = System.nanoTime() / 1000000L;
        if (n == 1) {
            boolean bl = attackHeld = n2 != 0;
            if (n2 == 1) {
                lastAttackMillis = l;
            }
        } else if (n == 3) {
            boolean bl = useHeld = n2 != 0;
            if (n2 == 1) {
                lastUseMillis = l;
            }
        }
    }

    public static boolean allowBeamParticle() {
        long l = System.nanoTime() / 1000000L;
        if (lastAttackMillis == Long.MIN_VALUE || l - lastAttackMillis > 900L) {
            return false;
        }
        if (useHeld && !attackHeld) {
            return false;
        }
        return lastUseMillis <= lastAttackMillis || attackHeld;
    }

    public static void reset() {
        attackHeld = false;
        useHeld = false;
        lastAttackMillis = Long.MIN_VALUE;
        lastUseMillis = Long.MIN_VALUE;
    }
}

