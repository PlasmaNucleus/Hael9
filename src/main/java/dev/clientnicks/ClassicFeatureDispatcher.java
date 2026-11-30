package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.ClassicExpandedStyle;
import dev.clientnicks.GuiEnhancer;
import dev.clientnicks.StarMobClassicControls;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

public final class ClassicFeatureDispatcher {
    private static Method idMethod;
    private static Method prepare;
    private static Method sub;
    private static Method adjust;
    private static Method action;
    private static Method hit;
    private static Method stateMethod;
    private static Field editKeyField;
    private static Field draftField;
    private static boolean warned;

    private ClassicFeatureDispatcher() {
    }

    public static boolean isClassicFeature(String string, Object object) {
        return "hotbarSize".equals(string) || "legacyAxes".equals(string) || "swordBlock".equals(string) || "hellstormTimer".equals(string) || "starMobHighlight".equals(string) || "roomAlerts".equals(string) || "inventorySearch".equals(string) || ("timeChanger".equals(string) || ("hideNametagHealth".equals(string) || "slotBinding".equals(string)));
    }

    public static int render(int n, Object object, Object object2, int n2, int n3, int n4, Object object3) {
        try {
            ClassicFeatureDispatcher.initialize();
            String string = (String)idMethod.invoke(null, object3);
            if ("starMobHighlight".equals(string)) {
                return StarMobClassicControls.render(n, object, object2, n2, n3, n4, object3);
            }
            if (!isClassicFeature(string, object3)) {
                return n;
            }
            if (!GuiEnhancer.display(object, object3)) {
                return n;
            }
            prepare.invoke(null, object);
            Field field = object.getClass().getDeclaredField("expanded");
            field.setAccessible(true);
            Set set = (Set)field.get(object);
            if (!set.contains(string)) {
                return n;
            }
            Object object4 = stateMethod.invoke(null, object);
            switch (string) {
                case "hotbarSize": {
                    n = stepper(object, object2, object4, n2, n3, n, n4, "hotbarScale", "Hotbar Size");
                    n = drawAction(object, object2, n2, n3, n, n4, "statsSizeInfo",
                            "Stats Size: " + ContainerSizes.label("hotbarScale"), "Follows Hotbar Size.");
                    n = stepper(object, object2, object4, n2, n3, n, n4, "inventoryScale", "Inventory Size");
                    n = stepper(object, object2, object4, n2, n3, n, n4, "chestScale", "Chest UI Size");
                    n = stepper(object, object2, object4, n2, n3, n, n4, "tooltipScale", "Item Tooltip Size");
                    break;
                }
                case "legacyAxes": {
                    n = toggle(object, object2, object4, n2, n3, n, n4, "legacyRagAxe", "Rag Axe", "Show Ragnarok as a golden axe.");
                    n = toggle(object, object2, object4, n2, n3, n, n4, "legacyAots", "Aots", "Show the Halberd of the Shredded as a diamond axe.");
                    break;
                }
                case "swordBlock": {
                    n = toggle(object, object2, object4, n2, n3, n, n4, "swordBlockRagnarok", "Ragnarok", "Skip the Sword Block animation while holding Ragnarok.");
                    n = toggle(object, object2, object4, n2, n3, n, n4, "swordBlockHalberd", "Halberd", "Skip the Sword Block animation while holding the Halberd of the Shredded.");
                    break;
                }
                case "hellstormTimer": {
                    n = toggle(object, object2, object4, n2, n3, n, n4, "hellstormRainbow", "Polychromatic", "Give the HELLSTORM alert animated rainbow colors.");
                    n = stepper(object, object2, object4, n2, n3, n, n4, "hellstormDuration", "Alert Ticks");
                    break;
                }
                case "slotBinding": {
                    int before=n;
                    n=drawAction(object,object2,n2,n3,n,n4,"slotBindKey","Binding Key: "+SlotBinding.keyLabel(),"Click, then press a keyboard key or mouse button. Escape cancels.");
                    registerHit(object4,n3+6,before+1,Math.max(1,n4-6),17,"slotBindKey","bindkey");
                    n=toggle(object,object2,object4,n2,n3,n,n4,"slotShowBound","Show Bound Slots","Show links and borders for bound inventory slots.");
                    n=toggle(object,object2,object4,n2,n3,n,n4,"slotHoverOnly","Hover Only","Show a pair when hovering either linked slot.");
                    n=toggle(object,object2,object4,n2,n3,n,n4,"slotDrawBorders","Draw Borders","Draw borders around linked slots.");
                    n=toggle(object,object2,object4,n2,n3,n,n4,"slotDrawLines","Draw Lines","Draw a line between linked slots.");
                    n=color(object,object2,object4,n2,n3,n,n4,"slotBorderColor","Border Color");
                    n=color(object,object2,object4,n2,n3,n,n4,"slotLineColor","Line Color");
                    break;
                }
                case "hideNametagHealth": {
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "healthSelf", "Your Health", "Hide your health line.");
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "healthOthers", "Other Players", "Hide health lines on other players.");
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "healthFirstPerson", "First Person", "Also hide selected health lines while in first person.");
                    break;
                }
                case "roomAlerts": {
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "alertClear", "Cleared", "Show a white check when a dungeon room is cleared.");
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "alertGreen", "Secrets Done", "Show a green check when room secrets are completed.");
                    n = ClassicFeatureDispatcher.stepper(object, object2, object4, n2, n3, n, n4, "alertDuration", "Ticks");
                    break;
                }
                case "inventorySearch": {
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "invLore", "Search item lore", "Include item lore when searching the inventory.");
                    n = ClassicFeatureDispatcher.toggle(object, object2, object4, n2, n3, n, n4, "invMath", "Enable calculator", "Allow calculations in the inventory search bar.");
                    n = ClassicFeatureDispatcher.color(object, object2, object4, n2, n3, n, n4, "invColor", "Hex Color");
                    break;
                }
                case "timeChanger": {
                    n = ClassicFeatureDispatcher.stepper(object, object2, object4, n2, n3, n, n4, "timeHour", "Time");
                    break;
                }
            }
            return n;
        }
        catch (Throwable throwable) {
            if (!warned) {
                warned = true;
                System.err.println("[hael9] Classic Expanded Controls (additional features): " + String.valueOf(throwable));
                throwable.printStackTrace();
            }
            return n;
        }
    }

    public static boolean handlesEnabled(String string) {
        return "legacyRagAxe".equals(string) || "legacyAots".equals(string) || "swordBlockRagnarok".equals(string) || "swordBlockHalberd".equals(string) || "hellstormRainbow".equals(string) || "slotShowBound".equals(string) || "slotHoverOnly".equals(string) || "slotDrawBorders".equals(string) || "slotDrawLines".equals(string) || "healthSelf".equals(string) || "healthOthers".equals(string) || "healthFirstPerson".equals(string) || "starMiniboss".equals(string) || "healthOnlySelf".equals(string) || "alertClear".equals(string) || "alertGreen".equals(string) || "invLore".equals(string) || "invMath".equals(string) || ClassicExpandedStyle.handlesEnabled(string);
    }

    public static boolean optionEnabled(String string) {
        return ClassicExpandedStyle.optionEnabled(string);
    }

    private static synchronized void initialize() throws ReflectiveOperationException {
        if (prepare != null) {
            return;
        }
        Class<ClassicExpandedStyle> clazz = ClassicExpandedStyle.class;
        Class<GuiEnhancer> clazz2 = GuiEnhancer.class;
        Method method = ClassicFeatureDispatcher.accessible(clazz2.getDeclaredMethod("id", Object.class));
        Method method2 = ClassicFeatureDispatcher.accessible(clazz.getDeclaredMethod("prepare", Object.class));
        Method method3 = ClassicFeatureDispatcher.accessible(clazz.getDeclaredMethod("sub", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class));
        Method method4 = ClassicFeatureDispatcher.accessible(clazz.getDeclaredMethod("adjust", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class, String.class));
        Method method5 = ClassicFeatureDispatcher.accessible(clazz.getDeclaredMethod("action", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class));
        Method method6 = ClassicFeatureDispatcher.accessible(clazz.getDeclaredMethod("hit", Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class));
        Method method7 = ClassicFeatureDispatcher.accessible(clazz2.getDeclaredMethod("state", Object.class));
        Class<?> clazz3 = Class.forName("dev.clientnicks.GuiEnhancer$State");
        Field field = ClassicFeatureDispatcher.accessible(clazz3.getDeclaredField("editKey"));
        Field field2 = ClassicFeatureDispatcher.accessible(clazz3.getDeclaredField("draft"));
        idMethod = method;
        sub = method3;
        adjust = method4;
        action = method5;
        hit = method6;
        stateMethod = method7;
        editKeyField = field;
        draftField = field2;
        prepare = method2;
    }

    private static Method accessible(Method method) {
        method.setAccessible(true);
        return method;
    }

    private static Field accessible(Field field) {
        field.setAccessible(true);
        return field;
    }

    private static int drawSub(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        return (Integer)sub.invoke(null, object, object2, n, n2, n3, n4, string, string2, string3);
    }

    private static int drawAdjust(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3, String string4) throws ReflectiveOperationException {
        return (Integer)adjust.invoke(null, object, object2, n, n2, n3, n4, string, string2, string3, string4);
    }

    private static int drawAction(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        return (Integer)action.invoke(null, object, object2, n, n2, n3, n4, string, string2, string3);
    }

    private static void registerHit(Object object, int n, int n2, int n3, int n4, String string, String string2) throws ReflectiveOperationException {
        hit.invoke(null, object, n, n2, n3, n4, string, string2);
    }

    private static int toggle(Object object, Object object2, Object object3, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        int n5 = n3;
        n3 = ClassicFeatureDispatcher.drawSub(object, object2, n, n2, n3, n4, string, string2, string3);
        ClassicFeatureDispatcher.registerHit(object3, n2 + 6, n5 + 1, Math.max(1, n4 - 6), 17, string, "toggle");
        return n3;
    }

    private static int stepper(Object object, Object object2, Object object3, int n, int n2, int n3, int n4, String string, String string2) throws ReflectiveOperationException {
        int n5 = n3;
        n3 = ClassicFeatureDispatcher.drawAdjust(object, object2, n, n2, n3, n4, string2, ContainerSizes.isSetting(string) ? ContainerSizes.label(string) : AddonOptions.get(string), string + "-", string + "+");
        ClassicFeatureDispatcher.registerHit(object3, n2 + n4 - 41, n5, 20, 18, string, "minus");
        ClassicFeatureDispatcher.registerHit(object3, n2 + n4 - 21, n5, 20, 18, string, "plus");
        return n3;
    }

    private static int color(Object object, Object object2, Object object3, int n, int n2, int n3, int n4, String string, String string2) throws ReflectiveOperationException {
        Object object4 = AddonOptions.get(string);
        if (string.equals(editKeyField.get(object3))) {
            object4 = String.valueOf(draftField.get(object3)) + "_";
        }
        int n5 = n3;
        n3 = ClassicFeatureDispatcher.drawAction(object, object2, n, n2, n3, n4, string, string2 + ": " + (String)object4, "Enter a hex color such as #FF5555, then press Enter.");
        ClassicFeatureDispatcher.registerHit(object3, n2 + 6, n5 + 1, Math.max(1, n4 - 6), 17, string, "edit");
        return n3;
    }
}

