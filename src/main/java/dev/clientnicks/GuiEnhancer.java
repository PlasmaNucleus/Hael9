package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.ClassicExpandedStyle;
import dev.clientnicks.ClassicFeatureDispatcher;
import dev.clientnicks.Rainbow;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public final class GuiEnhancer {
    private static final Set<String> CONFIG = Set.of("hotbarSize", "legacyAxes", "swordBlock", "hellstormTimer", "starMobHighlight", "roomAlerts", "mageBeam", "timeChanger", "inventorySearch", "hideNametagHealth", "slotBinding");
    private static final Map<Object, State> STATES = Collections.synchronizedMap(new WeakHashMap());

    private GuiEnhancer() {
    }

    private static State state(Object object2) {
        return STATES.computeIfAbsent(object2, object -> new State());
    }

    private static Object field(Object object, String string) throws Exception {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Object call(Object object, String string) throws Exception {
        Method method = object.getClass().getDeclaredMethod(string, new Class[0]);
        method.setAccessible(true);
        return method.invoke(object, new Object[0]);
    }

    private static int dimension(Object object, String string, int n) {
        try {
            return ((Number)GuiEnhancer.field(object, string)).intValue();
        }
        catch (Exception exception) {
            return n;
        }
    }

    private static String id(Object object) {
        try {
            return String.valueOf(GuiEnhancer.call(object, "id"));
        }
        catch (Exception exception) {
            return "";
        }
    }

    public static boolean display(Object object, Object object2) {
        String string = GuiEnhancer.state((Object)object).query.trim().toLowerCase(Locale.ROOT);
        if (string.isEmpty()) {
            return true;
        }
        try {
            return GuiEnhancer.id(object2).toLowerCase(Locale.ROOT).contains(string) || String.valueOf(GuiEnhancer.call(object2, "label")).toLowerCase(Locale.ROOT).contains(string);
        }
        catch (Exception exception) {
            return false;
        }
    }

    public static void beginFrame(Object object) {
        GuiEnhancer.state((Object)object).hits.clear();
    }

    private static void rect(Object object, Object object2, int n, int n2, int n3, int n4, int n5) {
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        try {
            Method method = object.getClass().getDeclaredMethod("rect", Class.forName("net.minecraft.client.gui.GuiGraphicsExtractor"), Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            method.setAccessible(true);
            method.invoke(object, object2, n, n2, n3, n4, n5);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static void text(Object object, Object object2, String string, int n, int n2, int n3) {
        try {
            Method method = object.getClass().getDeclaredMethod("text", Class.forName("net.minecraft.client.gui.GuiGraphicsExtractor"), String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            method.setAccessible(true);
            method.invoke(object, object2, string, n, n2, n3);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static boolean expanded(Object object, String string) {
        try {
            return ((Set)GuiEnhancer.field(object, "expanded")).contains(string);
        }
        catch (Exception exception) {
            return false;
        }
    }

    private static String shortLabel(String string) {
        return switch (string) {
            case "starColor", "beamColor", "invColor" -> "Hex Color:";
            case "starStarred" -> "Starred";
            case "starFel" -> "Fel";
            case "starBat" -> "Bats";
            case "alertClear" -> "Cleared";
            case "alertGreen" -> "Green check";
            case "alertDuration" -> "Duration";
            case "beamWidth" -> "Width";
            case "beamDuration" -> "Duration";
            case "beamRainbow" -> "Polychrome";
            case "beamHideSheep" -> "Hide Mage Sheep";
            case "invLore" -> "Lore";
            case "invMath" -> "Math";
            case "timeHour" -> "Time";
            default -> string;
        };
    }

    private static String value(String string) {
        if (string.equals("timeHour")) {
            double d = AddonOptions.decimal("timeHour", 12.0);
            int n = (int)d;
            return String.format(Locale.ROOT, "%02d:%02d", n, (int)Math.round((d - (double)n) * 60.0));
        }
        return AddonOptions.isBoolean(string) ? (AddonOptions.yes(string) ? "ON" : "OFF") : AddonOptions.get(string);
    }

    private static void rainbowBox(Object object, Object object2, int n, int n2, int n3, int n4) {
        try {
            Method method = object.getClass().getDeclaredMethod("rainbow", Class.forName("net.minecraft.client.gui.GuiGraphicsExtractor"), Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Boolean.TYPE);
            method.setAccessible(true);
            method.invoke(object, object2, n, n2, n3, n4, true);
        }
        catch (Throwable throwable) {
            GuiEnhancer.rect(object, object2, n, n2, n3, n4, -11031352);
        }
    }

    public static int toggleColor(String string) {
        if (!AddonOptions.yes(string)) {
            return -6773586;
        }
        if (VisualSettings.get("staticEnabledColor")) {
            return -10307362;
        }
        long l = System.currentTimeMillis() / 50L;
        float f = ((float)(l % 80L) / 80.0f + (float)Math.floorMod(string.hashCode(), 23) / 100.0f) % 1.0f;
        return 0xFF000000 | Rainbow.hsbToRgb(f, 0.75f, 1.0f);
    }

    public static int inline(int n, Object object, Object object2, int n2, int n3, int n4, Object object3) {
        if (ClassicFeatureDispatcher.isClassicFeature(GuiEnhancer.id(object3), "starMobHighlight")) {
            return ClassicFeatureDispatcher.render(n, object, object2, n2, n3, n4, object3);
        }
        String string = GuiEnhancer.id(object3);
        if (string.equals("mageBeam")) {
            return ClassicExpandedStyle.mageBeam(n, object, object2, n2, n3, n4, object3);
        }
        if (!(CONFIG.contains(string) && GuiEnhancer.display(object, object3) && GuiEnhancer.expanded(object, string))) {
            return n;
        }
        State state = GuiEnhancer.state(object);
        for (String string2 : AddonOptions.keys(string)) {
            boolean bl;
            int n5 = n;
            int n6 = Math.max(30, n4 - 6);
            if (n5 < 39 || n5 > GuiEnhancer.dimension(object, "height", 360) - 40) {
                n += 23;
                continue;
            }
            GuiEnhancer.rect(object, object2, n3 + 6, n5, n6, 21, -601408944);
            if (AddonOptions.isBoolean(string2) && AddonOptions.yes(string2)) {
                GuiEnhancer.rainbowBox(object, object2, n3 + 6, n5, n6, 21);
                GuiEnhancer.rect(object, object2, n3 + 11, n5, 2, 21, -655361);
            }
            GuiEnhancer.text(object, object2, GuiEnhancer.shortLabel(string2), n3 + 17, n5 + 6, -1);
            int n7 = n3 + n6;
            boolean bl2 = bl = string2.equals("timeHour") || string2.equals("alertDuration") || string2.equals("beamWidth") || string2.equals("beamDuration");
            if (bl) {
                GuiEnhancer.rect(object, object2, n7 - 61, n5 + 2, 15, 17, -13345925);
                GuiEnhancer.rect(object, object2, n7 - 16, n5 + 2, 15, 17, -13345925);
                GuiEnhancer.text(object, object2, "-", n7 - 56, n5 + 5, -2428420);
                GuiEnhancer.text(object, object2, "+", n7 - 12, n5 + 5, -2428420);
                String string3 = GuiEnhancer.value(string2);
                GuiEnhancer.text(object, object2, string3, n7 - 43, n5 + 6, -8591361);
                state.hits.add(new Hit(n7 - 61, n5, 16, 21, string2, "minus"));
                state.hits.add(new Hit(n7 - 17, n5, 17, 21, string2, "plus"));
            } else if (AddonOptions.isBoolean(string2)) {
                GuiEnhancer.text(object, object2, GuiEnhancer.value(string2), n7 - 22, n5 + 6, AddonOptions.yes(string2) ? -1 : -6773586);
                state.hits.add(new Hit(n3 + 6, n5, n6, 21, string2, "toggle"));
            } else {
                boolean bl3 = string2.equals(state.editKey);
                String string4 = bl3 ? state.draft : AddonOptions.get(string2);
                int n8 = Math.max(n3 + 62, n7 - 7 - string4.length() * 6);
                GuiEnhancer.text(object, object2, string4 + (bl3 ? "_" : ""), n8, n5 + 6, bl3 ? (AddonOptions.valid(string2, state.draft) ? -6684691 : -17511) : -10307362);
                state.hits.add(new Hit(n3 + 6, n5, n6, 21, string2, "edit"));
            }
            n += 23;
        }
        return n + 2;
    }

    private static void installSearch(Object object, State state) {
        if (state.searchWidget != null || state.widgetError) {
            return;
        }
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.gui.Font");
            Class<?> clazz2 = Class.forName("net.minecraft.network.chat.Component");
            Class<?> clazz3 = Class.forName("net.minecraft.client.gui.components.EditBox");
            Object object2 = GuiEnhancer.field(object, "font");
            Object object3 = clazz2.getMethod("literal", String.class).invoke(null, "Search Features");
            int n = GuiEnhancer.dimension(object, "width", 640);
            int n2 = GuiEnhancer.dimension(object, "height", 360);
            int n3 = Math.min(235, Math.max(110, n - 28));
            int n4 = (n - n3) / 2;
            int n5 = Math.max(30, n2 - 32);
            Object obj = clazz3.getConstructor(clazz, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, clazz2).newInstance(object2, n4, n5, n3, 19, object3);
            clazz3.getMethod("setMaxLength", Integer.TYPE).invoke(obj, 60);
            clazz3.getMethod("setHint", clazz2).invoke(obj, object3);
            clazz3.getMethod("setResponder", Consumer.class).invoke(obj, (Consumer<String>)(string -> {
                state.query = string;
            }));
            Class<?> clazz4 = Class.forName("net.minecraft.client.gui.screens.Screen");
            Method method = null;
            for (Method method2 : clazz4.getDeclaredMethods()) {
                if (!method2.getName().equals("addRenderableWidget") || method2.getParameterCount() != 1) continue;
                method = method2;
                break;
            }
            if (method == null) {
                throw new NoSuchMethodException("Screen.addRenderableWidget");
            }
            method.setAccessible(true);
            method.invoke(object, obj);
            state.searchWidget = obj;
        }
        catch (Throwable throwable) {
            state.widgetError = true;
            System.err.println("[hael9] Native search box unavailable: " + String.valueOf(throwable));
        }
    }

    public static void draw(Object object, Object object2) {
        State state;
        block3: {
            state = GuiEnhancer.state(object);
            GuiEnhancer.installSearch(object, state);
            if (state.searchWidget != null) {
                try {
                    int n = GuiEnhancer.dimension(object, "width", 640);
                    int n2 = GuiEnhancer.dimension(object, "height", 360);
                    int n3 = Math.min(235, Math.max(110, n - 28));
                    Class<?> clazz = state.searchWidget.getClass();
                    clazz.getMethod("setX", Integer.TYPE).invoke(state.searchWidget, (n - n3) / 2);
                    clazz.getMethod("setY", Integer.TYPE).invoke(state.searchWidget, Math.max(30, n2 - 32));
                    clazz.getMethod("setWidth", Integer.TYPE).invoke(state.searchWidget, n3);
                    Method method = clazz.getMethod("extractRenderState", Class.forName("net.minecraft.client.gui.GuiGraphicsExtractor"), Integer.TYPE, Integer.TYPE, Float.TYPE);
                    method.invoke(state.searchWidget, object2, GuiEnhancer.dimension(object, "hoverX", 0), GuiEnhancer.dimension(object, "hoverY", 0), Float.valueOf(0.0f));
                    return;
                }
                catch (Throwable throwable) {
                    if (state.widgetError) break block3;
                    state.widgetError = true;
                    System.err.println("[hael9] Native search render: " + String.valueOf(throwable));
                }
            }
        }
        int n = GuiEnhancer.dimension(object, "width", 640);
        int n4 = GuiEnhancer.dimension(object, "height", 360);
        int n5 = Math.min(235, Math.max(110, n - 28));
        int n6 = (n - n5) / 2;
        int n7 = Math.max(30, n4 - 32);
        GuiEnhancer.rect(object, object2, n6 - 1, n7 - 1, n5 + 2, 20, -11302483);
        GuiEnhancer.rect(object, object2, n6, n7, n5, 18, -283299772);
        String string = state.query.isEmpty() && !state.searchFocus ? "Search Features" : state.query + (state.searchFocus ? "_" : "");
        GuiEnhancer.text(object, object2, string, n6 + 7, n7 + 5, state.searchFocus ? -6623489 : -4928039);
    }

    private static void textFocus(Object screen, boolean focused) {
        UiTextInput.focus(screen, focused);
    }

    public static void closeScreen(Object screen) {
        State state=state(screen);
        state.editKey=null; state.draft=""; state.searchFocus=false;
        textFocus(screen,false);
        LbTickInput.cancel();
        SlotBinding.cancelCapture();
        STATES.remove(screen);
    }

    private static void save(State state) {
        if (state.editKey != null && AddonOptions.valid(state.editKey, state.draft)) {
            AddonOptions.set(state.editKey, state.draft);
        }
        state.editKey = null;
        state.draft = "";
    }

    private static void adjust(String string, int n) {
        if (ContainerSizes.isSetting(string)) { ContainerSizes.adjust(string, n); return; }
        if (string.equals("hellstormDuration")) {
            int ticks = HellstormTimer.alertDuration();
            AddonOptions.set(string, Integer.toString(Math.clamp(ticks + n * 5, 5, 1200)));
            return;
        }
        if (string.equals("starOpacity")) {
            int steps=(int)Math.round(AddonOptions.decimal(string,0.25)*20);
            AddonOptions.set(string,String.format(Locale.ROOT,"%.2f",Math.max(0,Math.min(20,steps+n))/20.0));
            return;
        }
        if (string.equals("timeHour")) {
            double d = AddonOptions.decimal(string, 12.0);
            d = (double)((Math.round(d * 2.0) + (long)n + 48L) % 48L) / 2.0;
            AddonOptions.set(string, Double.toString(d));
            return;
        }
        int n2 = string.equals("alertDuration") || string.equals("beamDuration") ? 5 : 1;
        int n3 = AddonOptions.num(string, 10, 1, 1200);
        int n4 = string.equals("beamWidth") ? 30 : 1200;
        int n5 = Math.max(string.equals("alertDuration") ? 5 : 1, Math.min(n4, n3 + n * n2));
        AddonOptions.set(string, Integer.toString(n5));
    }

    public static boolean mouse(Object object, Object object2) {
        double d;
        double d2;
        int n;
        State state = GuiEnhancer.state(object);
        LbTickInput.cancel();
        try {
            n = ((Number)GuiEnhancer.call(object2, "button")).intValue();
            d2 = ((Number)GuiEnhancer.call(object2, "x")).doubleValue();
            d = ((Number)GuiEnhancer.call(object2, "y")).doubleValue();
        }
        catch (Exception exception) {
            return false;
        }
        int n2 = GuiEnhancer.dimension(object, "width", 640);
        int n3 = GuiEnhancer.dimension(object, "height", 360);
        int n4 = Math.min(235, Math.max(110, n2 - 28));
        int n5 = (n2 - n4) / 2;
        int n6 = Math.max(30, n3 - 32);
        if (state.searchWidget == null && n == 1 && d2 >= (double)(n5 - 1) && d2 <= (double)(n5 + n4 + 1) && d >= (double)(n6 - 1) && d <= (double)(n6 + 20)) {
            if (state.editKey != null) {
                GuiEnhancer.save(state);
            }
            state.searchFocus = true;
            return true;
        }
        if (state.editKey != null) {
            GuiEnhancer.save(state);
            GuiEnhancer.textFocus(object, false);
        }
        if (n == 1) {
            for (int i = state.hits.size() - 1; i >= 0; --i) {
                Hit hit = state.hits.get(i);
                if (!hit.inside(d2, d)) continue;
                state.searchFocus = false;
                switch (hit.operation) {
                    case "bindkey": { SlotBinding.beginCapture(); break; }
                    case "plus": {
                        GuiEnhancer.adjust(hit.key, 1);
                        break;
                    }
                    case "minus": {
                        GuiEnhancer.adjust(hit.key, -1);
                        break;
                    }
                    case "toggle": {
                        AddonOptions.set(hit.key, Boolean.toString(!AddonOptions.yes(hit.key)));
                        break;
                    }
                    case "edit": {
                        state.editKey = hit.key;
                        state.draft = "";
                        if (state.searchWidget != null) { try { state.searchWidget.getClass().getMethod("setFocused",boolean.class).invoke(state.searchWidget,false); } catch(Exception ignored) {} }
                        GuiEnhancer.textFocus(object, true);
                    }
                }
                return true;
            }
        }
        if (n == 3) {
            try {
                List list = (List)GuiEnhancer.field(object, "hits");
                for (int i = list.size() - 1; i >= 0; --i) {
                    Object e = list.get(i);
                    Method method = e.getClass().getDeclaredMethod("inside", Double.TYPE, Double.TYPE);
                    method.setAccessible(true);
                    if (!((Boolean)method.invoke(e, d2, d)).booleanValue()) continue;
                    String string = String.valueOf(GuiEnhancer.call(e, "id"));
                    int n7 = ((Number)GuiEnhancer.call(e, "kind")).intValue();
                    if (n7 == 0 && CONFIG.contains(string)) {
                        Set set = (Set)GuiEnhancer.field(object, "expanded");
                        if (!set.add(string)) {
                            set.remove(string);
                        }
                        state.searchFocus = false;
                        return true;
                    }
                    break;
                }
            }
            catch (Exception exception) {
                System.err.println("[hael9] Inline right click: " + String.valueOf(exception));
            }
        }
        state.searchFocus = false;
        return false;
    }

    public static boolean hexKey(Object screen, net.minecraft.client.input.KeyEvent event) {
        State editor = state(screen);
        if (editor.editKey != null && editor.editKey.endsWith("Color") && event.isPaste()) {
            String digits = HexPaste.read();
            if (digits != null) editor.draft = "#" + digits;
            return true;
        }
        return RankInput.hexKey(event);
    }

    public static boolean key(Object object, int n) {
        State state = GuiEnhancer.state(object);
        if (state.searchWidget != null && state.editKey == null) {
            return false;
        }
        if (state.editKey != null) {
            if (UiTextInput.escape(n)) {
                state.editKey = null;
                state.draft = "";
                GuiEnhancer.textFocus(object, false);
                return true;
            }
            if (UiTextInput.enter(n)) {
                GuiEnhancer.save(state);
                GuiEnhancer.textFocus(object, false);
                return true;
            }
            if (UiTextInput.delete(n)) state.draft="";
            if (UiTextInput.backspace(n) && !state.draft.isEmpty()) {
                state.draft = state.draft.substring(0, state.draft.length() - 1);
            }
            return true;
        }
        if (state.searchFocus) {
            if (UiTextInput.escape(n) || UiTextInput.enter(n)) {
                state.searchFocus = false;
                return true;
            }
            if (UiTextInput.backspace(n) && !state.query.isEmpty()) {
                state.query = state.query.substring(0, state.query.length() - 1);
            }
            return true;
        }
        return false;
    }

    public static boolean character(Object object, Object object2) {
        State state = GuiEnhancer.state(object);
        if (state.searchWidget != null && state.editKey == null) {
            return false;
        }
        if (state.editKey == null && !state.searchFocus) {
            return false;
        }
        try {
            int n = ((Number)GuiEnhancer.call(object2, "codepoint")).intValue();
            if (Character.isValidCodePoint(n) && !Character.isISOControl(n)) {
                String string = new String(Character.toChars(n));
                if (state.editKey != null) {
                    if (state.editKey.endsWith("Color")) {
                        if (string.equals("#")) state.draft = "#";
                        else if (string.matches("[0-9a-fA-F]")) {
                            if (state.draft.isEmpty()) state.draft = "#";
                            if (state.draft.length() < 7) state.draft += string.toUpperCase(Locale.ROOT);
                        }
                    } else if (state.draft.length() < 24) {
                        state.draft = state.draft + string;
                    }
                } else if (state.searchFocus && state.query.length() < 60) {
                    state.query = state.query + string;
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return true;
    }

    private static final class State {
        String query = "";
        String editKey;
        String draft = "";
        boolean searchFocus;
        Object searchWidget;
        boolean widgetError;
        List<Hit> hits = new ArrayList<Hit>();

        private State() {
        }
    }

    private static final class Hit {
        final int x;
        final int y;
        final int w;
        final int h;
        final String key;
        final String operation;

        Hit(int n, int n2, int n3, int n4, String string, String string2) {
            this.x = n;
            this.y = n2;
            this.w = n3;
            this.h = n4;
            this.key = string;
            this.operation = string2;
        }

        boolean inside(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}

