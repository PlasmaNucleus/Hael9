package dev.clientnicks;

import dev.clientnicks.HexPaste;
import dev.clientnicks.UiTextInput;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import java.util.Properties;
import net.minecraft.client.input.KeyEvent;

public final class RankInput {
    private static final Path PATH = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("hael9-chat-rank.properties");
    private static volatile String tag = "MVP+";
    private static volatile String rankHex = "55FFFF";
    private static volatile String plusHex = "000000";
    private static volatile String editField;
    private static String buffer;
    private static char pendingPrintable;

    private RankInput() {
    }

    private static void load() {
        try {
            if (!Files.isRegularFile(PATH, new LinkOption[0])) {
                return;
            }
            Properties properties = new Properties();
            try (InputStream inputStream = Files.newInputStream(PATH, new OpenOption[0]);){
                properties.load(inputStream);
            }
            tag = RankInput.validTag(properties.getProperty("tag", tag));
            rankHex = RankInput.hex(properties.getProperty("rankHex", rankHex), rankHex);
            plusHex = RankInput.hex(properties.getProperty("plusHex", plusHex), plusHex);
        }
        catch (Exception exception) {
            System.err.println("[hael9] rank settings load: " + String.valueOf(exception));
        }
    }

    private static void save() {
        try {
            Files.createDirectories(PATH.getParent(), new FileAttribute[0]);
            Properties properties = new Properties();
            properties.setProperty("tag", tag);
            properties.setProperty("rankHex", rankHex);
            properties.setProperty("plusHex", plusHex);
            try (OutputStream outputStream = Files.newOutputStream(PATH, new OpenOption[0]);){
                properties.store(outputStream, "hael9 local chat rank settings");
            }
        }
        catch (Exception exception) {
            System.err.println("[hael9] rank settings save: " + String.valueOf(exception));
        }
    }

    private static String validTag(String string) {
        String string2 = string = string == null ? "" : string.strip().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9+_-]", "");
        return string.length() > 18 ? string.substring(0, 18) : (string.isEmpty() ? "MVP+" : string);
    }

    private static String hex(String string, String string2) {
        if (string == null) {
            return string2;
        }
        return (string = string.strip().replace("#", "").toUpperCase(Locale.ROOT)).matches("[A-F0-9]{6}") ? string : string2;
    }

    public static String tag() {
        return tag;
    }

    public static int rankColor() {
        return Integer.parseInt(rankHex, 16);
    }

    public static int plusColor() {
        return Integer.parseInt(plusHex, 16);
    }

    public static boolean isEditing() {
        return editField != null;
    }

    private static void finish(boolean bl) {
        if (editField == null) {
            return;
        }
        if (bl) {
            if (editField.equals("tag")) {
                tag = RankInput.validTag(buffer);
            } else if (editField.equals("rank")) {
                rankHex = RankInput.hex(buffer, rankHex);
            } else {
                plusHex = RankInput.hex(buffer, plusHex);
            }
            RankInput.save();
        }
        editField = null;
        buffer = "";
        pendingPrintable = '\u0000';
    }

    public static boolean clicked(String string) {
        String string2 = switch (string) {
            case "rankTagField" -> "tag";
            case "rankHexField" -> "rank";
            case "plusHexField" -> "plus";
            default -> null;
        };
        if (string2 == null) {
            RankInput.finish(true);
            return false;
        }
        if (string2.equals(editField)) {
            return true;
        }
        RankInput.finish(true);
        editField = string2;
        buffer = "";
        return true;
    }

    public static boolean key(int n) {
        if (editField == null) {
            return false;
        }
        if (n == 256) {
            RankInput.finish(false);
            return false;
        }
        if (n == 257 || n == 335) {
            RankInput.finish(true);
            return true;
        }
        if (n == 259) {
            if (!buffer.isEmpty()) {
                buffer = buffer.substring(0, buffer.length() - 1);
            }
            return true;
        }
        if (n == 261) {
            buffer = "";
            return true;
        }
        char c = '\u0000';
        if (n >= 48 && n <= 57) {
            c = (char)n;
        } else if (n >= 320 && n <= 329) {
            c = (char)(48 + n - 320);
        } else if (n >= 65 && n <= 90) {
            c = (char)n;
        } else if (n == 334 || n == 61) {
            c = (char)43;
        } else if (n == 45) {
            c = (char)45;
        }
        if (c != '\u0000' && RankInput.addCharacter(c)) {
            pendingPrintable = c;
            return true;
        }
        pendingPrintable = '\u0000';
        return true;
    }

    public static boolean character(Object object) {
        if (editField == null || object == null) {
            return false;
        }
        try {
            int n = ((Number)object.getClass().getMethod("codepoint", new Class[0]).invoke(object, new Object[0])).intValue();
            if (!Character.isValidCodePoint(n)) {
                return true;
            }
            String string = new String(Character.toChars(n)).toUpperCase(Locale.ROOT);
            if (string.length() != 1) {
                return true;
            }
            char c = string.charAt(0);
            if (c == pendingPrintable) {
                pendingPrintable = '\u0000';
                return true;
            }
            pendingPrintable = '\u0000';
            RankInput.addCharacter(c);
            return true;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return false;
        }
    }

    private static boolean addCharacter(char c) {
        if (editField == null) {
            return false;
        }
        if (editField.equals("tag")) {
            if (buffer.length() < 18 && "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789+_-".indexOf(c) >= 0) {
                buffer = buffer + c;
                return true;
            }
        } else if (buffer.length() < 6 && "ABCDEF0123456789".indexOf(c) >= 0) {
            buffer = buffer + c;
            return true;
        }
        return false;
    }

    public static int render(Object object, Object object2, int n, int n2, int n3, int n4, Object object3) {
        try {
            Method method = null;
            for (Method stringArray2 : object.getClass().getDeclaredMethods()) {
                if (!stringArray2.getName().equals("action") || stringArray2.getParameterCount() != 8) continue;
                method = stringArray2;
                break;
            }
            if (method == null) {
                return n3;
            }
            method.setAccessible(true);
            Object[] objectArray = new String[]{"rankTagField", "rankHexField", "plusHexField"};
            String[] stringArray3 = new String[]{"tag", "rank", "plus"};
            String[] stringArray4 = new String[]{"Rank: ", "Rank Hex: #", "Plus Hex: #"};
            String[] stringArray = new String[]{tag, rankHex, plusHex};
            String[] stringArray2 = new String[]{"Click to replace rank text. Type then Enter; Escape exits menu.", "Click to replace RGB hex, then Enter to save.", "Click to replace plus RGB hex, then Enter to save."};
            for (int i = 0; i < 3; ++i) {
                String string = stringArray3[i].equals(editField) ? (buffer.isEmpty() ? "_|" : buffer + "|") : stringArray[i];
                n3 = ((Number)method.invoke(object, object2, n, n2, n3, n4, objectArray[i], stringArray4[i] + string, stringArray2[i])).intValue();
            }
            return n3;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return n3;
        }
    }

    static {
        buffer = "";
        RankInput.load();
    }

    public static boolean hexKey(KeyEvent keyEvent) {
        if (!"rank".equals(editField) && !"plus".equals(editField)) {
            return false;
        }
        int n = keyEvent.shortcutKey();
        if (keyEvent.isPaste()) {
            String string = HexPaste.read();
            if (string != null) {
                buffer = string;
            }
            pendingPrintable = '\u0000';
        } else if (UiTextInput.enter(n)) {
            RankInput.finish(true);
        } else if (UiTextInput.escape(n)) {
            RankInput.finish(false);
        } else if (UiTextInput.backspace(n) && !buffer.isEmpty()) {
            buffer = buffer.substring(0, buffer.length() - 1);
        } else if (UiTextInput.delete(n)) {
            buffer = "";
        }
        return true;
    }
}

