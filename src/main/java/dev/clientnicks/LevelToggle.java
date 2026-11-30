package dev.clientnicks;

import dev.clientnicks.LevelSettings;
import java.util.function.Supplier;

public final class LevelToggle
implements Supplier<String>,
Runnable {
    private final int kind;

    public LevelToggle(int n) {
        this.kind = n;
    }

    @Override
    public String get() {
        return switch (this.kind) {
            case 0 -> "Chat: " + (LevelSettings.hideChat ? "ON" : "OFF");
            case 1 -> "Tab: " + (LevelSettings.hideTab ? "ON" : "OFF");
            default -> "Nametag: " + (LevelSettings.hideNametag ? "ON" : "OFF");
        };
    }

    @Override
    public void run() {
        switch (this.kind) {
            case 0: {
                LevelSettings.setHideChat(!LevelSettings.hideChat);
                break;
            }
            case 1: {
                LevelSettings.setHideTab(!LevelSettings.hideTab);
                break;
            }
            default: {
                LevelSettings.setHideNametag(!LevelSettings.hideNametag);
            }
        }
    }
}

