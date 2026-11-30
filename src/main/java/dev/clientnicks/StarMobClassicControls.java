package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.ClassicExpandedStyle;
import dev.clientnicks.GuiEnhancer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

public final class StarMobClassicControls {
    private static final String FEATURE = "starMobHighlight";
    private static final String COLOR = "starColor";
    private static Method prepare;
    private static Method sub;
    private static Method action;
    private static Method adjust;
    private static Method hit;
    private static Method state;
    private static Field editKey;
    private static Field draft;
    private static volatile boolean warned;

    private StarMobClassicControls() {
    }

    private static synchronized void initialize() throws ReflectiveOperationException {
        if (prepare != null) {
            return;
        }
        Class<ClassicExpandedStyle> clazz = ClassicExpandedStyle.class;
        prepare = StarMobClassicControls.accessible(clazz.getDeclaredMethod("prepare", Object.class));
        sub = StarMobClassicControls.accessible(clazz.getDeclaredMethod("sub", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class));
        adjust = StarMobClassicControls.accessible(clazz.getDeclaredMethod("adjust", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class, String.class));
        action = StarMobClassicControls.accessible(clazz.getDeclaredMethod("action", Object.class, Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, String.class));
        hit = StarMobClassicControls.accessible(clazz.getDeclaredMethod("hit", Object.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class));
        state = StarMobClassicControls.accessible(GuiEnhancer.class.getDeclaredMethod("state", Object.class));
        Class<?> clazz2 = Class.forName("dev.clientnicks.GuiEnhancer$State");
        editKey = StarMobClassicControls.accessible(clazz2.getDeclaredField("editKey"));
        draft = StarMobClassicControls.accessible(clazz2.getDeclaredField("draft"));
    }

    private static Method accessible(Method method) {
        method.setAccessible(true);
        return method;
    }

    private static Field accessible(Field field) {
        field.setAccessible(true);
        return field;
    }

    private static int drawToggle(Object object, Object object2, Object object3, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        int n5 = n3;
        n3 = (Integer)sub.invoke(null, object, object2, n, n2, n3, n4, string, string2, string3);
        hit.invoke(null, object3, n2 + 6, n5 + 1, Math.max(1, n4 - 6), 17, string, "toggle");
        return n3;
    }

    public static int render(int n, Object object, Object object2, int n2, int n3, int n4, Object object3) {
        try {
            if (!GuiEnhancer.display(object, object3)) {
                return n;
            }
            StarMobClassicControls.initialize();
            prepare.invoke(null, object);
            Field field = StarMobClassicControls.accessible(object.getClass().getDeclaredField("expanded"));
            Set set = (Set)field.get(object);
            if (!set.contains(FEATURE)) {
                return n;
            }
            Object object4 = state.invoke(null, object);
            n = StarMobClassicControls.drawToggle(object, object2, object4, n2, n3, n, n4, "starStarred", "Starred Mobs", "Highlight starred dungeon mobs.");
            n = StarMobClassicControls.drawToggle(object, object2, object4, n2, n3, n, n4, "starFel", "Fels", "Highlight Fels in dungeons.");
            n = StarMobClassicControls.drawToggle(object, object2, object4, n2, n3, n, n4, "starBat", "Bats", "Highlight dungeon bats.");
            n = StarMobClassicControls.drawToggle(object, object2, object4, n2, n3, n, n4, "starMiniboss", "Minibosses", "Highlight Shadow Assassins, Lost Adventurers, Angry Archaeologists and King Midas.");
            int opacityY=n;
            n=(Integer)adjust.invoke(null,object,object2,n2,n3,n,n4,"Opacity",String.format(java.util.Locale.ROOT,"%.2f",AddonOptions.decimal("starOpacity",0.25)),"starOpacity-","starOpacity+");
            hit.invoke(null,object4,n3+n4-41,opacityY,20,18,"starOpacity","minus");
            hit.invoke(null,object4,n3+n4-21,opacityY,20,18,"starOpacity","plus");
            Object object5 = AddonOptions.get(COLOR);
            if (COLOR.equals(editKey.get(object4))) {
                object5 = String.valueOf(draft.get(object4)) + "_";
            }
            int n5 = n;
            n = (Integer)action.invoke(null, object, object2, n2, n3, n, n4, COLOR, "Hex Color: " + (String)object5, "Enter a hex color such as #FF5555, then press Enter.");
            hit.invoke(null, object4, n3 + 6, n5 + 1, Math.max(1, n4 - 6), 17, COLOR, "edit");
            return n;
        }
        catch (Throwable throwable) {
            if (!warned) {
                warned = true;
                System.err.println("[hael9] Classic Expanded Controls for Star Mob Highlight failed: " + String.valueOf(throwable));
                throwable.printStackTrace();
            }
            return n;
        }
    }
}

