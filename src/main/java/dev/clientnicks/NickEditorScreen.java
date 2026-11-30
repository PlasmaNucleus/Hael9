package dev.clientnicks;

import dev.clientnicks.NickEntry;
import dev.clientnicks.NickManager;
import dev.clientnicks.Rainbow;
import dev.clientnicks.VisualsScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class NickEditorScreen
extends Screen {
    private static final int WHITE = -854794;
    private static final int MUTED = -5522235;
    private static final int ACCENT = -9846817;
    private EditBox player;
    private EditBox nick;
    private boolean chroma;
    private String status = "";
    private int statusColor = -5522235;
    private int px;
    private int py;
    private int listOffset;
    private final List<Hit> hits = new ArrayList<Hit>();

    public NickEditorScreen() {
        super(Component.literal("hael9 - Nickname Editor"));
    }

    @Override
    protected void init() {
        String string = this.player == null ? "" : this.player.getValue();
        String string2 = this.nick == null ? "" : this.nick.getValue();
        super.init();
        this.px = (this.width - 310) / 2;
        this.py = Math.max(4, (this.height - 244) / 2);
        this.hits.clear();
        this.player = new EditBox(this.font, this.px + 12, this.py + 32, 286, 18, Component.literal("Player name"));
        this.nick = new EditBox(this.font, this.px + 12, this.py + 73, 286, 18, Component.literal("Custom display name"));
        this.player.setMaxLength(32);
        this.nick.setMaxLength(48);
        this.player.setValue(string);
        this.nick.setValue(string2);
        this.player.setFocused(true);
        this.nick.setFocused(false);
    }

    private void text(GuiGraphicsExtractor guiGraphicsExtractor, String string, int n, int n2, int n3) {
        guiGraphicsExtractor.text(this.font, string, n, n2, n3, true);
    }

    private void fill(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, int n5) {
        if (n3 > 0 && n4 > 0) {
            guiGraphicsExtractor.fill(n, n2, n + n3, n2 + n4, n5);
        }
    }

    private void button(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, int n5, String string, boolean bl) {
        this.fill(guiGraphicsExtractor, n2, n3, n4, n5, bl ? -767922813 : -450416069);
        if (bl) {
            this.fill(guiGraphicsExtractor, n2, n3, 2, n5, -9846817);
        }
        this.text(guiGraphicsExtractor, string, n2 + (n4 - this.font.width(string)) / 2, n3 + (n5 - 9) / 2, -854794);
        this.hits.add(new Hit(n, n2, n3, n4, n5));
    }

    private void preview(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        String string = this.nick.getValue().trim();
        String string2 = this.player.getValue().trim();
        if (string.isEmpty()) {
            String string3 = string = string2.isEmpty() ? "Player" : string2;
        }
        if (this.chroma) {
            int n3 = n;
            long l = System.currentTimeMillis();
            for (int i = 0; i < string.length(); ++i) {
                String string4 = string.substring(i, i + 1);
                this.text(guiGraphicsExtractor, string4, n3, n2, 0xFF000000 | Rainbow.color(l, NickManager.speed, NickManager.saturation, (float)i * 13.0f, 0));
                n3 += this.font.width(string4);
            }
        } else {
            this.text(guiGraphicsExtractor, string, n, n2, -854794);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        this.hits.clear();
        this.fill(guiGraphicsExtractor, 0, 0, this.width, this.height, 0x77000000);
        this.fill(guiGraphicsExtractor, this.px - 1, this.py - 1, 312, 246, -16447479);
        this.fill(guiGraphicsExtractor, this.px, this.py, 310, 244, -401532640);
        this.fill(guiGraphicsExtractor, this.px, this.py, 310, 2, -9846817);
        this.text(guiGraphicsExtractor, "hael9  /  Nickname Editor", this.px + 12, this.py + 10, -854794);
        this.text(guiGraphicsExtractor, "Player", this.px + 12, this.py + 22, -5522235);
        this.text(guiGraphicsExtractor, "Custom Name", this.px + 12, this.py + 63, -5522235);
        this.player.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        this.nick.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        this.button(guiGraphicsExtractor, 0, this.px + 12, this.py + 98, 80, 21, "Save", false);
        this.button(guiGraphicsExtractor, 1, this.px + 96, this.py + 98, 82, 21, "Remove", false);
        this.button(guiGraphicsExtractor, 2, this.px + 182, this.py + 98, 116, 21, "Chroma: " + (this.chroma ? "ON" : "OFF"), this.chroma);
        this.text(guiGraphicsExtractor, "Preview:", this.px + 12, this.py + 128, -5522235);
        this.preview(guiGraphicsExtractor, this.px + 69, this.py + 128);
        this.text(guiGraphicsExtractor, "Saved Names", this.px + 12, this.py + 151, -5522235);
        List<NickEntry> list = NickManager.list();
        this.listOffset = Math.max(0, Math.min(this.listOffset, Math.max(0, list.size() - 4)));
        for (int i = 0; i < 4 && i + this.listOffset < list.size(); ++i) {
            NickEntry nickEntry = list.get(i + this.listOffset);
            int n3 = this.py + 164 + i * 16;
            this.fill(guiGraphicsExtractor, this.px + 12, n3, 286, 15, -987681482);
            String string = nickEntry.player + " -> " + (nickEntry.nick.isEmpty() ? nickEntry.player : nickEntry.nick) + (nickEntry.rainbow ? " *" : "");
            if (string.length() > 43) {
                string = string.substring(0, 40) + "...";
            }
            this.text(guiGraphicsExtractor, string, this.px + 17, n3 + 3, -854794);
            this.hits.add(new Hit(100 + i, this.px + 12, n3, 286, 15));
        }
        this.text(guiGraphicsExtractor, this.status, this.px + 12, this.py + 231, this.statusColor);
        this.button(guiGraphicsExtractor, 3, this.px + 255, this.py + 9, 43, 16, "Done", false);
    }

    private void load(NickEntry nickEntry) {
        this.player.setValue(nickEntry.player);
        this.nick.setValue(nickEntry.nick);
        this.chroma = nickEntry.rainbow;
        this.status = "Editing " + nickEntry.player;
        this.statusColor = -5522235;
    }

    private void save() {
        String string = this.player.getValue().trim();
        String string2 = this.nick.getValue().trim();
        if (!string.matches("[A-Za-z0-9_.]{1,32}")) {
            this.status = "Enter a valid player name";
            this.statusColor = -36238;
            return;
        }
        if (string2.isEmpty() && !this.chroma) {
            this.status = "Enter a nickname or enable Chroma";
            this.statusColor = -36238;
            return;
        }
        NickManager.set(string, string2, this.chroma);
        this.status = "Saved " + string;
        this.statusColor = -7667788;
    }

    private void remove() {
        String string = this.player.getValue().trim();
        boolean bl = NickManager.remove(string);
        this.status = bl ? "Removed " + string : "No nickname saved for " + string;
        this.statusColor = bl ? -7667788 : -18311;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        if (mouseButtonEvent.button() == 1) {
            for (Hit hit : this.hits) {
                if (!hit.contains(mouseButtonEvent.x(), mouseButtonEvent.y())) continue;
                switch (hit.id) {
                    case 0: {
                        this.save();
                        break;
                    }
                    case 1: {
                        this.remove();
                        break;
                    }
                    case 2: {
                        this.chroma = !this.chroma;
                        break;
                    }
                    case 3: {
                        Minecraft.getInstance().gui.setScreen(new VisualsScreen());
                        break;
                    }
                    default: {
                        int n = hit.id - 100 + this.listOffset;
                        List<NickEntry> list = NickManager.list();
                        if (n < 0 || n >= list.size()) break;
                        this.load(list.get(n));
                    }
                }
                return true;
            }
        }
        boolean bl2 = mouseButtonEvent.x() >= (double)(this.px + 12) && mouseButtonEvent.x() < (double)(this.px + 298) && mouseButtonEvent.y() >= (double)(this.py + 32) && mouseButtonEvent.y() < (double)(this.py + 50);
        boolean bl3 = mouseButtonEvent.x() >= (double)(this.px + 12) && mouseButtonEvent.x() < (double)(this.px + 298) && mouseButtonEvent.y() >= (double)(this.py + 73) && mouseButtonEvent.y() < (double)(this.py + 91);
        this.player.setFocused(bl2);
        this.nick.setFocused(bl3);
        if (bl2) {
            this.player.onClick(mouseButtonEvent, bl);
            return true;
        }
        if (bl3) {
            this.nick.onClick(mouseButtonEvent, bl);
            return true;
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        int n = Math.max(0, NickManager.list().size() - 4);
        this.listOffset = Math.max(0, Math.min(n, this.listOffset - (int)Math.signum(d4)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (keyEvent.key() == 40 || keyEvent.key() == 88) {
            this.save();
            return true;
        }
        if (keyEvent.key() == 43) {
            boolean bl = this.player.isFocused();
            this.player.setFocused(!bl);
            this.nick.setFocused(bl);
            return true;
        }
        if (this.player.isFocused() && this.player.keyPressed(keyEvent)) {
            return true;
        }
        if (this.nick.isFocused() && this.nick.keyPressed(keyEvent)) {
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.player.isFocused() && this.player.charTyped(characterEvent)) {
            return true;
        }
        if (this.nick.isFocused() && this.nick.charTyped(characterEvent)) {
            return true;
        }
        return super.charTyped(characterEvent);
    }

    private static final class Hit {
        final int id;
        final int x;
        final int y;
        final int w;
        final int h;

        Hit(int n, int n2, int n3, int n4, int n5) {
            this.id = n;
            this.x = n2;
            this.y = n3;
            this.w = n4;
            this.h = n5;
        }

        boolean contains(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}

