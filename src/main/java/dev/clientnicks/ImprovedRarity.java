package dev.clientnicks;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ImprovedRarity {
    private static final Pattern CODES = Pattern.compile("(?i)\u00a7[0-9a-fk-or]");
    private static final Pattern BASE = Pattern.compile("(?i)^(VERY SPECIAL|SUPREME|LEGENDARY|UNCOMMON|ULTIMATE|SPECIAL|DIVINE|MYTHIC|COMMON|EPIC|RARE)(?=\\s|$)");
    private static final Pattern TYPE = Pattern.compile("(?i)^(?:DUNGEON |SHINY |RIFT(?:[- ]TRANSFERABLE)? )*(?:DEPLOYABLE|SLAYER SWORD|SWORD|LONGSWORD|ARROW POISON|ARROW|SHORTBOW|BOW|TRAVEL SCROLL|FISHING ROD PART|FISHING ROD HOOK|FISHING ROD LINE|FISHING ROD SINKER|ROD PART|ROD HOOK|ROD LINE|ROD SINKER|FISHING LINE|HOOK|SINKER|LINE|HELMET|CHESTPLATE|LEGGINGS|BOOTS|ACCESSORY|ITEM|TOOL|PICKAXE|AXE|HOE|SHOVEL|FISHING ROD|ROD|WAND|PET(?: ITEM)?|BLOCK|CONSUMABLE|DRILL|MINION|DYE|EQUIPMENT|NECKLACE|CLOAK|BELT|GLOVES|BRACELET|GAUNTLET|MEMENTO|MATERIAL|GEMSTONE|ARMOR|BLADE|REFORGE STONE|HAT|RUNE|POWER STONE|COSMETIC|WEAPON|FISHING WEAPON|DUNGEON ITEM|DUNGEON SWORD|DUNGEON ARMOR)(?:\\s+(?:RIFT[- ]TRANSFERABLE|SHINY|DUNGEON|ITEM|PET))*(?:\\s+[A-Z])?$", 2);

    private ImprovedRarity() {
    }

    public static int fromText(String string) {
        if (string == null || string.isBlank() || string.length() > 160) {
            return -1;
        }
        String string2 = CODES.matcher(string).replaceAll("").replace('\u00a0', ' ').trim().toUpperCase(Locale.ROOT);
        string2 = string2.replaceAll("^[^A-Z]+", "").replaceAll("[^A-Z]+$", "");
        string2 = string2.replaceAll("\\s+", " ").trim();
        string2 = string2.replaceFirst("^(?:[A-Z] )?(?:SHINY |RIFT[- ]TRANSFERABLE )+", "");
        Matcher matcher = BASE.matcher(string2 = string2.replaceFirst("^[A-Z] (?=(?:VERY SPECIAL|SUPREME|LEGENDARY|UNCOMMON|ULTIMATE|SPECIAL|DIVINE|MYTHIC|COMMON|EPIC|RARE)\\b)", ""));
        if (!matcher.find()) {
            return -1;
        }
        String string3 = matcher.group(1);
        String string4 = string2.substring(matcher.end()).strip();
        if (!string4.isEmpty() && !TYPE.matcher(string4).matches()) {
            return -1;
        }
        return switch (string3) {
            case "VERY SPECIAL", "SPECIAL" -> 0xFF5555;
            case "SUPREME", "ULTIMATE", "EPIC" -> 0xAA00AA;
            case "LEGENDARY" -> 0xFFAA00;
            case "UNCOMMON" -> 0x55FF55;
            case "DIVINE" -> 0x55FFFF;
            case "MYTHIC" -> 0xFF55FF;
            case "COMMON" -> 0xFFFFFF;
            case "RARE" -> 0x5555FF;
            default -> -1;
        };
    }
}

