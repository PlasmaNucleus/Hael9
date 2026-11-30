package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.VisualSettings;

public final class StarMobRules {
    private StarMobRules() {
    }

    public static boolean eligible(String string, String string2) {
        String string3;
        if (!VisualSettings.get("starMobHighlight")) {
            return false;
        }
        String string4 = string3 = string == null ? "" : string.replaceAll("(?i)\u00a7[0-9a-fk-or]", "");
        if (AddonOptions.yes("starStarred") && (string3.contains("\u272f") || string3.contains("\u2730") || string3.contains("\u272a") || string3.contains("\u2b50") || string3.contains("\u2605"))) {
            return true;
        }
        if (AddonOptions.yes("starFel") && string3.matches("(?i).*\\bFel\\b.*")) {
            return true;
        }
        return AddonOptions.yes("starBat") && (string2 != null && string2.toLowerCase().contains("bat") || string3.matches("(?i).*\\bBat\\b.*"));
    }

    public static int color() {
        return AddonOptions.color("starColor", -43691);
    }
}

