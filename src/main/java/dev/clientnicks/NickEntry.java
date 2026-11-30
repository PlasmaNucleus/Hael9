package dev.clientnicks;

import java.util.Locale;

public final class NickEntry {
    public final String player;
    public final String nick;
    public final boolean rainbow;
    final int[] lowerCps;

    public NickEntry(String string, String string2, boolean bl) {
        this.player = string;
        this.nick = string2 == null ? "" : string2;
        this.rainbow = bl;
        this.lowerCps = string.toLowerCase(Locale.ROOT).codePoints().toArray();
    }
}

