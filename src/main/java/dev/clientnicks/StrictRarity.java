package dev.clientnicks;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StrictRarity {
    private static final Pattern CODES = Pattern.compile("(?i)\\u00a7[0-9a-fk-or]");
    private static final String RARITY_WORD = "(VERY SPECIAL|SUPREME|LEGENDARY|UNCOMMON|ULTIMATE|SPECIAL|DIVINE|MYTHIC|COMMON|EPIC|RARE)";
    private static final String ITEM_TYPE = "(?: (?:DUNGEON )?(?:SWORD|LONGSWORD|SHORTBOW|BOW|HELMET|CHESTPLATE|LEGGINGS|BOOTS|ACCESSORY|ITEM|TOOL|PICKAXE|AXE|HOE|SHOVEL|FISHING ROD|ROD|WAND|PET|BLOCK|CONSUMABLE|DRILL|MINION|DYE|EQUIPMENT|NECKLACE|CLOAK|BELT|GLOVES|BRACELET|GAUNTLET|MEMENTO|MATERIAL|GEMSTONE|ARMOR|BLADE|REFORGE STONE|HAT|RUNE|POWER STONE|COSMETIC|WEAPON|FISHING WEAPON|FISHING ROD|DUNGEON ITEM|DUNGEON SWORD|DUNGEON ARMOR))?";
    private static final Pattern RARITY = Pattern.compile("^(VERY SPECIAL|SUPREME|LEGENDARY|UNCOMMON|ULTIMATE|SPECIAL|DIVINE|MYTHIC|COMMON|EPIC|RARE)(?: (?:DUNGEON )?(?:SWORD|LONGSWORD|SHORTBOW|BOW|HELMET|CHESTPLATE|LEGGINGS|BOOTS|ACCESSORY|ITEM|TOOL|PICKAXE|AXE|HOE|SHOVEL|FISHING ROD|ROD|WAND|PET|BLOCK|CONSUMABLE|DRILL|MINION|DYE|EQUIPMENT|NECKLACE|CLOAK|BELT|GLOVES|BRACELET|GAUNTLET|MEMENTO|MATERIAL|GEMSTONE|ARMOR|BLADE|REFORGE STONE|HAT|RUNE|POWER STONE|COSMETIC|WEAPON|FISHING WEAPON|FISHING ROD|DUNGEON ITEM|DUNGEON SWORD|DUNGEON ARMOR))?$");
    private static final String DECOR_BEFORE = "(?:(?:[\\p{S}\\p{P}]{1,2}\\s*|[\\p{L}\\p{N}]\\s+))?";
    private static final String DECOR_AFTER = "(?:\\s*(?:[\\p{S}\\p{P}]{1,2})|\\s+[\\p{L}\\p{N}])?";
    private static final Pattern DECORATED = Pattern.compile("^(?:(?:[\\p{S}\\p{P}]{1,2}\\s*|[\\p{L}\\p{N}]\\s+))?(VERY SPECIAL|SUPREME|LEGENDARY|UNCOMMON|ULTIMATE|SPECIAL|DIVINE|MYTHIC|COMMON|EPIC|RARE)(?: (?:DUNGEON )?(?:SWORD|LONGSWORD|SHORTBOW|BOW|HELMET|CHESTPLATE|LEGGINGS|BOOTS|ACCESSORY|ITEM|TOOL|PICKAXE|AXE|HOE|SHOVEL|FISHING ROD|ROD|WAND|PET|BLOCK|CONSUMABLE|DRILL|MINION|DYE|EQUIPMENT|NECKLACE|CLOAK|BELT|GLOVES|BRACELET|GAUNTLET|MEMENTO|MATERIAL|GEMSTONE|ARMOR|BLADE|REFORGE STONE|HAT|RUNE|POWER STONE|COSMETIC|WEAPON|FISHING WEAPON|FISHING ROD|DUNGEON ITEM|DUNGEON SWORD|DUNGEON ARMOR))?(?:\\s*(?:[\\p{S}\\p{P}]{1,2})|\\s+[\\p{L}\\p{N}])?$");

    private StrictRarity() {
    }

    public static int fromText(String string) {
        if (string == null || string.isBlank()) {
            return -1;
        }
        String string2 = CODES.matcher(string).replaceAll("").strip().replace('\u00a0', ' ').replaceAll("\\s+", " ");
        if (string2.isEmpty() || string2.length() > 100) {
            return -1;
        }
        Matcher matcher = RARITY.matcher(string2);
        if (!matcher.matches() && !(matcher = DECORATED.matcher(string2)).matches()) {
            return -1;
        }
        return switch (matcher.group(1)) {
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

