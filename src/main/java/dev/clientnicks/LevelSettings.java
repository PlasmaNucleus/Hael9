package dev.clientnicks;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Properties;

public final class LevelSettings {
    public static volatile boolean hideChat;
    public static volatile boolean hideTab;
    public static volatile boolean hideNametag;
    public static volatile boolean showOwnNametag;
    public static volatile boolean hideNametagBackground;
    private static final ThreadLocal<ArrayDeque<Integer>> CONTEXT;
    private static volatile Class<?> bufferClass;
    private static volatile Field cpsField;
    private static volatile Field stylesField;
    private static volatile Field lengthField;
    private static volatile Field nameTagField;
    private static volatile Class<?> nameTagStateClass;
    private static volatile Method stripComponentMethod;

    private LevelSettings() {
    }

    private static Path configFile() {
        try {
            Class<?> clazz = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Path path = (Path)clazz.getMethod("getConfigDir", new Class[0]).invoke(object, new Object[0]);
            return path.resolve("clientnicks-level-visibility.properties");
        }
        catch (Throwable throwable) {
            return Path.of("config", "clientnicks-level-visibility.properties");
        }
    }

    public static synchronized void load() {
        Path path = LevelSettings.configFile();
        Properties properties = new Properties();
        if (Files.isRegularFile(path, new LinkOption[0])) {
            try (BufferedReader bufferedReader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
                properties.load(bufferedReader);
            }
            catch (Exception exception) {
                System.err.println("[hael9] Could not load level visibility config: " + String.valueOf(exception));
            }
        }
        hideChat = Boolean.parseBoolean(properties.getProperty("hideChat", "false"));
        hideTab = Boolean.parseBoolean(properties.getProperty("hideTab", "false"));
        hideNametag = Boolean.parseBoolean(properties.getProperty("hideNametag", "false"));
        showOwnNametag = Boolean.parseBoolean(properties.getProperty("showOwnNametag", "false"));
        hideNametagBackground = Boolean.parseBoolean(properties.getProperty("hideNametagBackground", "false"));
        if (!Files.exists(path, new LinkOption[0])) {
            LevelSettings.save();
        }
    }

    public static synchronized void setHideChat(boolean bl) {
        hideChat = bl;
        LevelSettings.save();
    }

    public static synchronized void setHideTab(boolean bl) {
        hideTab = bl;
        LevelSettings.save();
    }

    public static synchronized void setHideNametag(boolean bl) {
        hideNametag = bl;
        LevelSettings.save();
    }

    public static synchronized void setShowOwnNametag(boolean bl) {
        showOwnNametag = bl;
        LevelSettings.save();
    }

    public static synchronized void setHideNametagBackground(boolean bl) {
        hideNametagBackground = bl;
        LevelSettings.save();
    }

    private static synchronized void save() {
        Path path = LevelSettings.configFile();
        Properties properties = new Properties();
        properties.setProperty("hideChat", Boolean.toString(hideChat));
        properties.setProperty("hideTab", Boolean.toString(hideTab));
        properties.setProperty("hideNametag", Boolean.toString(hideNametag));
        properties.setProperty("showOwnNametag", Boolean.toString(showOwnNametag));
        properties.setProperty("hideNametagBackground", Boolean.toString(hideNametagBackground));
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8, new OpenOption[0]);){
                properties.store(bufferedWriter, "hael9 - display / level / nametag settings");
            }
        }
        catch (Exception exception) {
            System.err.println("[hael9] Could not save level visibility config: " + String.valueOf(exception));
        }
    }

    public static void beginChat() {
        CONTEXT.get().push(1);
    }

    public static void beginTab() {
        CONTEXT.get().push(2);
    }

    public static void endContext() {
        ArrayDeque<Integer> arrayDeque = CONTEXT.get();
        if (!arrayDeque.isEmpty()) {
            arrayDeque.pop();
        }
        if (arrayDeque.isEmpty()) {
            CONTEXT.remove();
        }
    }

    public static boolean shouldHideCurrent() {
        ArrayDeque<Integer> arrayDeque = CONTEXT.get();
        if (arrayDeque.isEmpty()) {
            return false;
        }
        return switch (arrayDeque.peek()) {
            case 1 -> hideChat;
            case 2 -> hideTab;
            default -> false;
        };
    }

    public static boolean stripCurrentPrefix(Object object) {
        return LevelSettings.shouldHideCurrent() && LevelSettings.removeLevelPrefix(object);
    }

    public static boolean removeLevelPrefix(Object object) {
        if (object == null) {
            return false;
        }
        try {
            int n;
            LevelSettings.ensureBufferFields(object);
            int[] nArray = (int[])cpsField.get(object);
            Object[] objectArray = (Object[])stylesField.get(object);
            int n2 = lengthField.getInt(object);
            if (n2 < 3) {
                return false;
            }
            for (n = 0; n < n2 && (nArray[n] == 32 || nArray[n] == 9); ++n) {
            }
            int n3 = n;
            int n4 = 0;
            while (n3 < n2 && nArray[n3] == 91) {
                int n5;
                int n6;
                int n7 = n3 + 1;
                for (n6 = 0; n7 < n2 && nArray[n7] >= 48 && nArray[n7] <= 57 && n6 < 5; ++n7, ++n6) {
                }
                if (n6 > 0 && n7 < n2 && nArray[n7] == 93) {
                    for (n5 = n7 + 1; n5 < n2 && (nArray[n5] == 32 || nArray[n5] == 9); ++n5) {
                    }
                    n4 = n3 == n ? 0 : n3;
                    int n8 = n2 - n5;
                    int n9 = n4 + n8;
                    System.arraycopy(nArray, n5, nArray, n4, n8);
                    System.arraycopy(objectArray, n5, objectArray, n4, n8);
                    Arrays.fill(nArray, n9, n2, 0);
                    Arrays.fill(objectArray, n9, n2, null);
                    lengthField.setInt(object, n9);
                    return true;
                }
                for (n5 = n7; n5 < n2 && nArray[n5] != 93; ++n5) {
                }
                if (n5 >= n2) {
                    return false;
                }
                for (n3 = n5 + 1; n3 < n2 && (nArray[n3] == 32 || nArray[n3] == 9); ++n3) {
                }
            }
            return false;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static synchronized void ensureBufferFields(Object object) throws Exception {
        if (bufferClass == object.getClass()) {
            return;
        }
        Class<?> clazz = object.getClass();
        Field field = clazz.getDeclaredField("cps");
        Field field2 = clazz.getDeclaredField("st");
        Field field3 = clazz.getDeclaredField("n");
        field.setAccessible(true);
        field2.setAccessible(true);
        field3.setAccessible(true);
        bufferClass = clazz;
        cpsField = field;
        stylesField = field2;
        lengthField = field3;
    }

    public static void stripNametag(Object object) {
        if (!hideNametag || object == null) {
            return;
        }
        try {
            Object object2;
            Field field = nameTagField;
            if (field == null || nameTagStateClass != object.getClass()) {
                field = object.getClass().getField("nameTag");
                field.setAccessible(true);
                nameTagField = field;
                nameTagStateClass = object.getClass();
            }
            if ((object2 = field.get(object)) == null) {
                return;
            }
            Method method = stripComponentMethod;
            if (method == null || !method.getParameterTypes()[0].isInstance(object2)) {
                Class<?> clazz = Class.forName("dev.clientnicks.TextReplacer");
                for (Method method2 : clazz.getDeclaredMethods()) {
                    if (!method2.getName().equals("stripLevelComponent") || method2.getParameterCount() != 1 || !method2.getParameterTypes()[0].isInstance(object2)) continue;
                    method2.setAccessible(true);
                    method = method2;
                    stripComponentMethod = method2;
                    break;
                }
            }
            if (method != null) {
                field.set(object, method.invoke(null, object2));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        CONTEXT = ThreadLocal.withInitial(ArrayDeque::new);
        LevelSettings.load();
    }
}

