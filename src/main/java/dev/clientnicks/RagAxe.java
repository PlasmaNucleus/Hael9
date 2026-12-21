package dev.clientnicks;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

/**
 * Rag Axe: alerts when the Ragnarock Axe ability is cast or cancelled, and reports the strength it gave.
 *
 * <p>A finished cast is heard as Hypixel's wolf howl sound at pitch 1.4920635 while holding the axe; a cancelled
 * cast is the "Ragnarock was cancelled due to ..." chat line. Same detection as Odin's Ragnarock module
 * (github.com/odtheking/Odin, BSD-3).
 */
public final class RagAxe {
    public static final String FEATURE = "ragAxe";
    private static final String FAILED = "Rag Failed";
    private static final String CASTED = "Rag Casted";
    private static final float CAST_PITCH = 1.4920635f;
    private static final long ALERT_NANOS = 2_000_000_000L;
    private static final Pattern CANCELLED = Pattern.compile("Ragnarock was cancelled due to (?:being hit|taking damage)!");
    private static final Pattern STRENGTH = Pattern.compile("Strength: \\+(\\d+)");
    private static final CompoundTag AXE_ID = new CompoundTag();
    static { AXE_ID.putString("id", "RAGNAROCK_AXE"); }

    // Chat, sound handling and HUD drawing all run on the client thread.
    private static String alert = "";
    private static int alertColor;
    private static long alertUntil;

    private RagAxe() {
    }

    /** Alert size in percent, 100 to 400 in steps of 50 so the scaled text stays on whole pixels. */
    public static int sizePercent() {
        return AddonOptions.num("ragSize", 200, 100, 400);
    }

    public static void onChat(Component message) {
        if (message == null || !VisualSettings.get(FEATURE) || !AddonOptions.yes("ragFailAlert")) return;
        String text = message.getString().replaceAll("§.", "").strip();
        if (CANCELLED.matcher(text).find()) show(FAILED, 0xFFFF5555);
    }

    /** Called on the client thread for every incoming packet. */
    public static void onPacket(Packet<?> raw) {
        if (raw instanceof ClientboundSoundPacket packet) onSound(packet);
    }

    private static void onSound(ClientboundSoundPacket packet) {
        if (!VisualSettings.get(FEATURE) || Math.abs(packet.getPitch() - CAST_PITCH) > 0.001f) return;
        // Hypixel plays its own "hypixel_skyblock:mob.wolf_howl1"/"2" sound (older: vanilla wolf death).
        String sound = packet.getSound().value().location().toString();
        if (!sound.contains("wolf_howl") && !(sound.contains("wolf") && sound.endsWith("death"))) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack held = mc.player.getMainHandItem();
        CustomData data = held.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.matchedBy(AXE_ID)) return;

        if (AddonOptions.yes("ragCastAlert")) show(CASTED, 0xFF55FF55);
        boolean tell = AddonOptions.yes("ragStrength");
        boolean announce = AddonOptions.yes("ragAnnounce");
        if (!tell && !announce) return;
        int gained = (int) (strength(held) * 1.5);
        if (tell) mc.gui.hud.getChat().addClientSystemMessage(rainbowPrefix().append(
                Component.literal(" Gained Strength: " + gained).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF)))));
        if (announce && mc.player.connection != null) mc.player.connection.sendCommand("pc [hael9] Gained Strength: " + gained);
    }

    public static void reset() {
        alert = "";
        alertUntil = 0;
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        if (alert.isEmpty() || System.nanoTime() > alertUntil || !VisualSettings.get(FEATURE)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        float scale = sizePercent() / 100f;
        float width = mc.font.width(alert) * scale;
        graphics.pose().pushMatrix();
        // Whole-pixel origin keeps the scaled font from blurring.
        graphics.pose().translate(Math.round(graphics.guiWidth() / 2f - width / 2f),
                Math.round(graphics.guiHeight() / 2f - mc.font.lineHeight * scale / 2f));
        graphics.pose().scale(scale, scale);
        if (AddonOptions.yes("ragRainbow")) {
            int x = 0;
            long now = System.currentTimeMillis();
            for (int i = 0; i < alert.length(); i++) {
                String letter = alert.substring(i, i + 1);
                float hue = ((now % Rainbow.CYCLE_MS) / (float) Rainbow.CYCLE_MS + i * 0.05f) % 1f;
                graphics.text(mc.font, letter, x, 0, Rainbow.hsbToRgb(hue, 0.65f, 1f));
                x += mc.font.width(letter);
            }
        } else {
            graphics.text(mc.font, alert, 0, 0, alertColor);
        }
        graphics.pose().popMatrix();
    }

    private static void show(String text, int color) {
        alert = text;
        alertColor = color;
        alertUntil = System.nanoTime() + ALERT_NANOS;
    }

    /** The base Strength stat from the item's lore, as Odin reads it. */
    private static int strength(ItemStack stack) {
        List<Component> lines = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).styledLines();
        for (Component line : lines) {
            String text = line.getString().replaceAll("§.", "").strip();
            if (!text.startsWith("Strength:")) continue;
            Matcher m = STRENGTH.matcher(text);
            return m.find() ? Integer.parseInt(m.group(1)) : 0;
        }
        return 0;
    }

    /** "[hael9]" with each letter a step further round the colour wheel. */
    private static MutableComponent rainbowPrefix() {
        String prefix = "[hael9]";
        MutableComponent out = Component.empty();
        for (int i = 0; i < prefix.length(); i++) {
            int rgb = Rainbow.hsbToRgb(i / (float) prefix.length(), 0.65f, 1f) & 0xFFFFFF;
            out.append(Component.literal(prefix.substring(i, i + 1)).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
        }
        return out;
    }
}
