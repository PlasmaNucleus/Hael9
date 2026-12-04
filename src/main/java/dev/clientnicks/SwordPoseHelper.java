package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class SwordPoseHelper {
    private static Object mc;
    private static Object player;

    private static final CompoundTag RAGNAROK = itemId("RAGNAROCK_AXE");
    private static final CompoundTag HALBERD = itemId("AXE_OF_THE_SHREDDED");
    private static final CompoundTag DAEDALUS = itemId("DAEDALUS_AXE");

    private static CompoundTag itemId(String id) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        return tag;
    }

    private static boolean excluded(ItemStack stack) {
        boolean skipRagnarok = AddonOptions.yes("swordBlockRagnarok");
        boolean skipHalberd = AddonOptions.yes("swordBlockHalberd");
        boolean skipDaedalus = AddonOptions.yes("swordBlockDaedalus");
        if (!skipRagnarok && !skipHalberd && !skipDaedalus) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && ((skipRagnarok && data.matchedBy(RAGNAROK))
                || (skipHalberd && data.matchedBy(HALBERD))
                || (skipDaedalus && data.matchedBy(DAEDALUS)));
    }

    /**
     * True while the Sword Block "Daedalus" option is on and the player is right-clicking with the
     * Daedalus Axe, so the first-person swing on use is not drawn. A left-click still swings.
     */
    public static boolean suppressDaedalusSwing() {
        if (!VisualSettings.get("swordBlock") || !AddonOptions.yes("swordBlockDaedalus")) return false;
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.player == null || !client.options.keyUse.isDown() || client.options.keyAttack.isDown()) {
            return false;
        }
        CustomData data = client.player.getMainHandItem().get(DataComponents.CUSTOM_DATA);
        return data != null && data.matchedBy(DAEDALUS);
    }

    public static boolean blocking() {
        if (!VisualSettings.get("swordBlock")) {
            return false;
        }
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            mc = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            player = clazz.getField("player").get(mc);
            if (player == null) {
                return false;
            }
            Object object = player.getClass().getMethod("getMainHandItem", new Class[0]).invoke(player, new Object[0]);
            if (((Boolean)object.getClass().getMethod("isEmpty", new Class[0]).invoke(object, new Object[0])).booleanValue()) {
                return false;
            }
            Object object2 = object.getClass().getMethod("getItem", new Class[0]).invoke(object, new Object[0]);
            if (!object2.toString().toLowerCase(Locale.ROOT).contains("sword")) {
                return false;
            }
            Object object3 = clazz.getField("options").get(mc);
            Object object4 = object3.getClass().getField("keyUse").get(object3);
            return (Boolean)object4.getClass().getMethod("isDown", new Class[0]).invoke(object4, new Object[0])
                    && !excluded((ItemStack)object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static void first(Object object, Object object2) {
        if (!SwordPoseHelper.blocking()) {
            return;
        }
        try {
            Class<?> clazz;
            double d = object2.toString().equalsIgnoreCase("LEFT") ? -1.0 : 1.0;
            try {
                clazz = Class.forName("com.ziyno.ziynoaddons.ZiynoConfig");
                if (Boolean.TRUE.equals(clazz.getMethod("swordBlockEnabled", new Class[0]).invoke(null, new Object[0]))) {
                    return;
                }
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                // empty catch block
            }
            object.getClass().getMethod("translate", Float.TYPE, Float.TYPE, Float.TYPE).invoke(object, Float.valueOf((float)(-0.045 * d)), Float.valueOf(-0.035f), Float.valueOf(0.0f));
            clazz = Class.forName("com.mojang.math.Axis");
            Object object3 = clazz.getField("YP").get(null);
            Object object4 = clazz.getField("XP").get(null);
            Object object5 = clazz.getField("ZP").get(null);
            object.getClass().getMethod("rotateDegrees", clazz, Float.TYPE).invoke(object, object3, Float.valueOf((float)(120.0 * d)));
            object.getClass().getMethod("rotateDegrees", clazz, Float.TYPE).invoke(object, object4, Float.valueOf(-76.0f));
            object.getClass().getMethod("rotateDegrees", clazz, Float.TYPE).invoke(object, object5, Float.valueOf((float)(-45.0 * d)));
            object.getClass().getMethod("scale", Float.TYPE, Float.TYPE, Float.TYPE).invoke(object, Float.valueOf(1.23f), Float.valueOf(1.23f), Float.valueOf(1.23f));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void third(Object object, Object object2) {
        if (!SwordPoseHelper.blocking()) {
            return;
        }
        try {
            int n = object2.getClass().getField("id").getInt(object2);
            int n2 = (Integer)player.getClass().getMethod("getId", new Class[0]).invoke(player, new Object[0]);
            if (n != n2) {
                return;
            }
            Object object3 = player.getClass().getMethod("getMainArm", new Class[0]).invoke(player, new Object[0]);
            String string = object3.toString().equals("LEFT") ? "leftArm" : "rightArm";
            Field field = object.getClass().getField(string);
            Object object4 = field.get(object);
            object4.getClass().getField("xRot").setFloat(object4, -0.95f);
            object4.getClass().getField("yRot").setFloat(object4, object3.toString().equals("LEFT") ? 0.28f : -0.28f);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

