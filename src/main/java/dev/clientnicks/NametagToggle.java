package dev.clientnicks;

import dev.clientnicks.LevelSettings;
import java.util.function.Supplier;

public final class NametagToggle
implements Supplier<String>,
Runnable {
    private final int kind;

    public NametagToggle(int n) {
        this.kind = n;
    }

    @Override
    public String get() {
        return this.kind == 3 ? "Own: " + (LevelSettings.showOwnNametag ? "ON" : "OFF") : "No BG: " + (LevelSettings.hideNametagBackground ? "ON" : "OFF");
    }

    @Override
    public void run() {
        if (this.kind == 3) {
            LevelSettings.setShowOwnNametag(!LevelSettings.showOwnNametag);
        } else {
            LevelSettings.setHideNametagBackground(!LevelSettings.hideNametagBackground);
        }
    }
}

