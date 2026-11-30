package dev.clientnicks;

import dev.clientnicks.SwordPoseHelper;

public final class SwordAttack {
    private SwordAttack() {
    }

    public static boolean isAttacking() {
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object2 = clazz.getField("options").get(object);
            Object object3 = object2.getClass().getField("keyAttack").get(object2);
            return Boolean.TRUE.equals(object3.getClass().getMethod("isDown", new Class[0]).invoke(object3, new Object[0]));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static boolean shouldBlockPose() {
        return SwordPoseHelper.blocking() && !SwordAttack.isAttacking();
    }

    public static boolean isBlockingWithoutAttack(Object object) {
        try {
            return Boolean.TRUE.equals(object.getClass().getMethod("isDown", new Class[0]).invoke(object, new Object[0])) && !SwordAttack.isAttacking();
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

