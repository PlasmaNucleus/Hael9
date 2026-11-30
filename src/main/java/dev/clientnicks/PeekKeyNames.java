package dev.clientnicks;

public final class PeekKeyNames {
    private PeekKeyNames() {
    }

    public static String label(int n) {
        if (n >= 4 && n <= 29) {
            return Character.toString((char)(65 + n - 4));
        }
        if (n >= 30 && n <= 38) {
            return Integer.toString(n - 29);
        }
        return switch (n) {
            case 39 -> "0";
            case 40 -> "Enter";
            case 41 -> "Escape";
            case 42 -> "Backspace";
            case 43 -> "Tab";
            case 44 -> "Space";
            case 45 -> "-";
            case 46 -> "=";
            case 47 -> "[";
            case 48 -> "]";
            case 49 -> "\\";
            case 51 -> ";";
            case 52 -> "'";
            case 53 -> "`";
            case 54 -> ",";
            case 55 -> ".";
            case 56 -> "/";
            case 58 -> "F1";
            case 59 -> "F2";
            case 60 -> "F3";
            case 61 -> "F4";
            case 62 -> "F5";
            case 63 -> "F6";
            case 64 -> "F7";
            case 65 -> "F8";
            case 66 -> "F9";
            case 67 -> "F10";
            case 68 -> "F11";
            case 69 -> "F12";
            case 0x400000E0 -> "Left Ctrl";
            case 1073742049 -> "Left Shift";
            case 1073742050 -> "Left Alt";
            case 224 -> "Left Ctrl";
            case 225 -> "Left Shift";
            case 226 -> "Left Alt";
            case 228 -> "Right Ctrl";
            case 229 -> "Right Shift";
            case 230 -> "Right Alt";
            default -> "Key " + n;
        };
    }
}

