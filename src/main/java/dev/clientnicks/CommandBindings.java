package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;

public final class CommandBindings {
    private static final List<Entry> entries = new ArrayList<Entry>();

    private CommandBindings() {
    }

    private static Path file() {
        try {
            Class<?> clazz = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            return ((Path)clazz.getMethod("getConfigDir", new Class[0]).invoke(object, new Object[0])).resolve("hael9-keybinds.properties");
        }
        catch (Throwable throwable) {
            return Path.of("config", "hael9-keybinds.properties");
        }
    }

    public static synchronized void load() {
        entries.clear();
        Properties properties = new Properties();
        Path path = CommandBindings.file();
        if (Files.isRegularFile(path, new LinkOption[0])) {
            try (BufferedReader bufferedReader = Files.newBufferedReader(path);){
                properties.load(bufferedReader);
            }
            catch (IOException iOException) {
                System.err.println("[hael9] keybind load failed: " + String.valueOf(iOException));
            }
        }
        for (String string : properties.stringPropertyNames()) {
            if (!string.startsWith("bind.") || !string.endsWith(".command")) continue;
            String string2 = string.substring(5, string.length() - 8);
            try {
                int n = string2.lastIndexOf(46);
                String string3 = string2.substring(0, n);
                int n2 = Integer.parseInt(string2.substring(n + 1));
                int n3 = Integer.parseInt(properties.getProperty("bind." + string3 + "." + n2 + ".key", "0"));
                String string4 = properties.getProperty(string, "").trim();
                if (n3 <= 0 || string4.isBlank()) continue;
                entries.add(new Entry(string3, n3, string4));
            }
            catch (Exception exception) {}
        }
    }

    public static synchronized List<Entry> forGroup(String string) {
        ArrayList<Entry> arrayList = new ArrayList<Entry>();
        for (Entry entry : entries) {
            if (!entry.group.equals(string)) continue;
            arrayList.add(entry);
        }
        return arrayList;
    }

    public static synchronized void upsert(String string, int n, String string2) {
        if (n <= 0 || string2 == null || string2.isBlank()) {
            return;
        }
        entries.removeIf(entry -> entry.group.equals(string) && entry.key == n);
        entries.add(new Entry(string, n, string2.trim()));
        CommandBindings.save();
    }

    public static synchronized boolean remove(String string, int n) {
        boolean bl = entries.removeIf(entry -> entry.group.equals(string) && entry.key == n);
        if (bl) {
            CommandBindings.save();
        }
        return bl;
    }

    private static synchronized void save() {
        Properties properties = new Properties();
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        for (Entry object2 : entries) {
            int bufferedWriter = hashMap.merge(object2.group, 1, Integer::sum) - 1;
            String string = "bind." + object2.group + "." + bufferedWriter;
            properties.setProperty(string + ".key", String.valueOf(object2.key));
            properties.setProperty(string + ".command", object2.command);
        }
        Path path = CommandBindings.file();
        Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            try (BufferedWriter atomicMoveNotSupportedException = Files.newBufferedWriter(path2, new OpenOption[0]);){
                properties.store(atomicMoveNotSupportedException, "hael9 command keybinds (SDL key codes)");
            }
            try {
                Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException iOException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException iOException) {
            System.err.println("[hael9] keybind save failed: " + String.valueOf(iOException));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void pressed(int n) {
        if (n <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        try {
            Object object = minecraft.getClass().getField("gui").get(minecraft);
            if (object.getClass().getMethod("screen", new Class[0]).invoke(object, new Object[0]) != null) {
                return;
            }
            Class<CommandBindings> clazz = CommandBindings.class;
            synchronized (CommandBindings.class) {
                ArrayList<Entry> arrayList = new ArrayList<Entry>(entries);
                // ** MonitorExit[var4_4] (shouldn't be in output)
                for (Entry entry : arrayList) {
                    if (entry.key != n || !VisualSettings.get(entry.group)) continue;
                    CommandBindings.send(minecraft, entry.command);
                }
            }
        }
        catch (Exception exception) {
            System.err.println("[hael9] Keybind dispatch: " + String.valueOf(exception));
        }
    }

    private static void send(Object object, String string) throws Exception {
        String string2 = string.strip();
        if (string2.startsWith("/")) {
            string2 = string2.substring(1);
        }
        if (string2.isEmpty() || string2.length() > 256 || string2.contains("\n")) {
            return;
        }
        Object object2 = object.getClass().getMethod("getConnection", new Class[0]).invoke(object, new Object[0]);
        if (object2 == null) {
            return;
        }
        for (String string3 : new String[]{"sendCommand", "sendChatCommand"}) {
            try {
                Method method = object2.getClass().getMethod(string3, String.class);
                method.invoke(object2, string2);
                return;
            }
            catch (NoSuchMethodException noSuchMethodException) {
            }
        }
        System.err.println("[hael9] No compatible client command sender found");
    }

    static {
        CommandBindings.load();
    }

    public record Entry(String group, int key, String command) {
    }
}

