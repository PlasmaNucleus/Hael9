package dev.clientnicks;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Venom Stacks: counts the hits you land on Storm (Floor 7, phase 2) as Mage, up to Venomous' limit of 40.
 *
 * <p>Storm is a wither, so the server plays a wither's hurt sound when he is hit. A sound does not say who
 * caused it, so one only counts when you left-clicked towards a wither shortly before it, and each click
 * pays for one hit. That leaves out hits by teammates, abilities and damage over time.
 *
 * <p>Every wither hurt sound of the phase is written to the game log with what was made of it, because
 * the sounds can only be checked on Hypixel itself.
 */
public final class VenomStacks {
    public static final String FEATURE = "venomStacks";
    private static final int MAX = 40;
    private static final String STARTED = "[BOSS] Storm: Pathetic Maxor, just like expected.";
    private static final String ENDED = "[BOSS] Storm: I should have known that I stood no chance.";
    /** How long the counter stays after Storm's last message. */
    private static final int HIDE_TICKS = 40;
    /** How long after a click its hit can still be heard: the ping plus the server's own delay. */
    private static final int CLICK_TICKS = 20;
    /** How often to look up your class, in ticks. */
    private static final int CLASS_TICKS = 20;
    private static final double REACH = 64;
    /** How far past a wither you may aim, because the server sees both of you a little later. */
    private static final double AIM_MARGIN = 2;
    /** Scripted boss sounds are this loud (Necron's death is a wither hurt sound at volume 15); hits are not. */
    private static final float SCRIPTED_VOLUME = 10;
    private static final int MAX_LOG_LINES = 300;
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");

    // Chat, packets, clicks, ticks and drawing all run on the client thread.
    private static boolean counting;
    private static boolean mage;
    private static int hideIn;
    private static int hits;
    private static int ticks;
    private static int lastHit;
    /** The ticks of clicks that have not led to a hit yet, oldest first. */
    private static final Deque<Integer> clicks = new ArrayDeque<>();
    private static int logLines;

    private VenomStacks() {
    }

    // ---- Phase ---------------------------------------------------------------------------

    public static void onChat(Component message) {
        String text = FORMATTING.matcher(message.getString()).replaceAll("").strip();
        if (text.equals(STARTED)) {
            reset();
            counting = true;
            readClass();
            System.out.println("[hael9] Venom Stacks: Storm started, " + (mage ? "you are Mage" : "you are not Mage"));
        } else if (text.equals(ENDED) && counting) {
            counting = false;
            hideIn = HIDE_TICKS;
            System.out.println("[hael9] Venom Stacks: Storm ended with " + hits + " hits");
        }
    }

    public static void reset() {
        counting = false;
        mage = false;
        hideIn = 0;
        hits = 0;
        lastHit = -1;
        ticks = 0;
        clicks.clear();
        logLines = 0;
    }

    private static void readClass() {
        LeapMenu.DungeonClass own = LeapMenu.ownClass();
        if (own != LeapMenu.DungeonClass.UNKNOWN) {
            mage = own == LeapMenu.DungeonClass.MAGE;
        }
    }

    public static void tick() {
        if (hideIn > 0) {
            hideIn--;
        }
        if (!counting) {
            return;
        }
        ticks++;
        if (ticks % CLASS_TICKS == 0) {
            readClass();
        }
        Minecraft mc = Minecraft.getInstance();
        // Holding the button only keeps swinging against a block.
        if (mc.gui.screen() == null && mc.options.keyAttack.isDown()
                && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
            onClick();
        }
        while (!clicks.isEmpty() && ticks - clicks.peekFirst() > CLICK_TICKS) {
            clicks.removeFirst();
        }
    }

    // ---- Hits ----------------------------------------------------------------------------

    /** Called for every left click in the world. */
    public static void onClick() {
        if (counting && mage && (clicks.isEmpty() || clicks.peekLast() != ticks) && aimsAtWither()) {
            clicks.addLast(ticks);
        }
    }

    private static boolean aimsAtWither() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return false;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(REACH));
        boolean found = false;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof WitherBoss) {
                found = true;
                AABB box = entity.getBoundingBox().inflate(AIM_MARGIN);
                if (box.contains(eye) || box.clip(eye, end).isPresent()) {
                    return true;
                }
            }
        }
        // Without a wither to check against, trust the click.
        return !found;
    }

    /** Called on the client thread for every incoming packet. */
    public static void onPacket(Packet<?> raw) {
        if (!counting || !mage) {
            return;
        }
        if (raw instanceof ClientboundSoundPacket packet) {
            onSound(packet.getSound().value().location().toString(), packet.getVolume(), packet.getPitch(),
                    new Vec3(packet.getX(), packet.getY(), packet.getZ()));
        } else if (raw instanceof ClientboundSoundEntityPacket packet) {
            Minecraft mc = Minecraft.getInstance();
            Entity source = mc.level == null ? null : mc.level.getEntity(packet.getId());
            onSound(packet.getSound().value().location().toString(), packet.getVolume(), packet.getPitch(),
                    source == null ? null : source.position());
        }
    }

    private static void onSound(String sound, float volume, float pitch, Vec3 place) {
        // Withermancers are wither skeletons, and Hypixel may use its own name for the sound.
        if (!sound.contains("wither") || !sound.contains("hurt") || sound.contains("skeleton")) {
            return;
        }
        String result;
        if (volume >= SCRIPTED_VOLUME) {
            result = "ignored, too loud for a hit";
        } else if (lastHit == ticks) {
            result = "ignored, same hit";
        } else if (clicks.isEmpty()) {
            result = "ignored, no click on Storm";
        } else {
            clicks.removeFirst();
            lastHit = ticks;
            hits = Math.min(MAX, hits + 1);
            result = "hit " + hits;
        }
        if (logLines++ < MAX_LOG_LINES) {
            LocalPlayer player = Minecraft.getInstance().player;
            String distance = player == null || place == null ? "?" : String.format(Locale.ROOT, "%.1f", place.distanceTo(player.position()));
            System.out.println("[hael9] Venom Stacks: " + result + " (" + sound + ", volume " + volume + ", pitch " + pitch
                    + ", " + distance + " blocks from you, tick " + ticks + ")");
        }
    }

    // ---- Drawing -------------------------------------------------------------------------

    /** Red below 20 hits, then yellow, light green from 30 and dark green from 35. */
    static int color(int count) {
        if (count < 20) {
            return 0xFFFF5555;
        }
        if (count < 30) {
            return 0xFFFFFF55;
        }
        return count < 35 ? 0xFF55FF55 : 0xFF00AA00;
    }

    public static final HudElement HUD = new HudElement() {
        @Override
        public String id() {
            return FEATURE;
        }

        @Override
        public String label() {
            return "Venom Stacks";
        }

        @Override
        public boolean enabled() {
            return VisualSettings.get(FEATURE);
        }

        @Override
        public boolean visible() {
            return mage && (counting || hideIn > 0);
        }

        @Override
        public double defaultX() {
            return 0.5;
        }

        @Override
        public double defaultY() {
            return 0.6;
        }

        @Override
        public int width(Font font) {
            return font.width(Integer.toString(MAX));
        }

        @Override
        public int height(Font font) {
            return 8;
        }

        @Override
        public void draw(GuiGraphicsExtractor graphics, Font font, int x, int y, boolean example) {
            int count = example && !visible() ? 25 : hits;
            String text = Integer.toString(count);
            // One digit goes in the middle of the space for two.
            graphics.text(font, text, x + (width(font) - font.width(text)) / 2, y, color(count), true);
        }
    };
}
