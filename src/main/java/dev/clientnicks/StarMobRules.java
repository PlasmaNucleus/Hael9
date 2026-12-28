package dev.clientnicks;

import java.util.regex.Pattern;

/** Tells the name tags of star mobs apart from everything else that Hypixel writes above mobs. */
public final class StarMobRules {
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    /**
     * A mob's name tag has a name and then its health, like "✯ Zombie Knight 1.2M❤". Damage numbers are
     * name tags too, and those of critical hits have stars around them, like "✧12,345✧" and "✯12,345✯".
     */
    private static final Pattern MOB_TAG = Pattern.compile("\\p{L}{2,}.*❤");
    /** The star of a star mob comes before its name. A star after the health is a Shuriken's mark. */
    private static final Pattern STAR_TAG = Pattern.compile("✯.*" + MOB_TAG.pattern());

    private StarMobRules() {
    }

    static String plain(String name) {
        return FORMATTING.matcher(name).replaceAll("");
    }

    /** Whether a name without colour codes is a mob's name tag. */
    static boolean isMobTag(String plainName) {
        return MOB_TAG.matcher(plainName).find();
    }

    /** Whether a name without colour codes is a star mob's name tag. */
    static boolean isStarTag(String plainName) {
        return STAR_TAG.matcher(plainName).find();
    }

    /** The colour of the inside of the boxes. */
    static int fillColor() {
        return AddonOptions.color("starColor", 0x40FF5555);
    }

    /** The colour of the lines on the edges of the boxes. */
    static int outlineColor() {
        return AddonOptions.color("starOutlineColor", 0xFFFF5555);
    }
}
