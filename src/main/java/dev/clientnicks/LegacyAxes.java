package dev.clientnicks;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class LegacyAxes {
    private static final CompoundTag RAG = match("RAGNAROCK_AXE");
    private static final CompoundTag AOTS = match("AXE_OF_THE_SHREDDED");
    private static final CompoundTag DAEDALUS = match("DAEDALUS_AXE");
    private static final CompoundTag DAEDALUS_FRAGGED = match("STARRED_DAEDALUS_AXE");
    private static final Identifier GOLD = Identifier.parse("hael9:legacy_golden_axe");
    private static final Identifier DIAMOND = Identifier.parse("hael9:legacy_diamond_axe");
    private static CompoundTag match(String id) {CompoundTag tag=new CompoundTag();tag.putString("id",id);return tag;}
    public static Identifier model(Identifier original,ItemStack stack) {
        if (!VisualSettings.get("legacyAxes")) return original;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return original;
        if (AddonOptions.yes("legacyRagAxe") && data.matchedBy(RAG)) return GOLD;
        if (AddonOptions.yes("legacyAots") && data.matchedBy(AOTS)) return DIAMOND;
        if (AddonOptions.yes("legacyDaeAxe") && (data.matchedBy(DAEDALUS) || data.matchedBy(DAEDALUS_FRAGGED))) return GOLD;
        return original;
    }
    public static Optional<Resource> texture(ResourceManager manager, Identifier path) {
        if (!path.getNamespace().equals("hael9")) return manager.getResource(path);
        String axe = switch(path.getPath()) {
            case "textures/legacy/golden_axe.png" -> "golden_axe";
            case "textures/legacy/diamond_axe.png" -> "diamond_axe";
            default -> null;
        };
        if (axe == null) return manager.getResource(path);
        Identifier vanilla = Identifier.withDefaultNamespace("textures/item/"+axe+".png");
        List<Resource> stack = manager.getResourceStack(vanilla);
        for (int i=stack.size()-1; i>=0; i--) {
            Resource resource=stack.get(i);
            if (resource.source().location().source() == PackSource.SERVER) continue;
            // Also recognize the named official pack if the player installed a local copy.
            String packName = resource.sourcePackId().toLowerCase(java.util.Locale.ROOT)
                    .replaceFirst("^file/", "").replaceFirst("\\.zip$", "").replaceAll("[^a-z0-9]", "");
            if (!packName.matches("hypixelskyblock(?:resourcepack|texturepack|pack)?(?:v?[0-9]+)?")) return Optional.of(resource);
        }
        return manager.getResource(path);
    }
}
