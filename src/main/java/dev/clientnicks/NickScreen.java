package dev.clientnicks;

import dev.clientnicks.LevelUi;
import dev.clientnicks.NickEntry;
import dev.clientnicks.NickManager;
import dev.clientnicks.Rainbow;
import dev.clientnicks.TextReplacer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class NickScreen
extends Screen {
    private static final int PW = 320;
    private static final int PH = 272;
    private static final int ROW_H = 13;
    private static final int ROWS = 4;
    private static final int WHITE = -1;
    private static final int GRAY = -5592406;
    private static final int RED = -43691;
    private static final int GREEN = -11141291;
    private PlainBox playerBox;
    private PlainBox nickBox;
    private boolean rainbow;
    private String status = "";
    private int statusColor = -5592406;
    private int listScroll;
    private int left;
    private int top;
    private final List<Btn> buttons = new ArrayList<Btn>();

    public NickScreen() {
        super(Component.literal("hael9"));
    }

    @Override
    protected void init() {
        super.init();
        String string = this.playerBox != null ? this.playerBox.getValue() : "";
        String string2 = this.nickBox != null ? this.nickBox.getValue() : "";
        this.left = (this.width - 320) / 2;
        this.top = Math.max(4, (this.height - 358) / 2);
        this.playerBox = new PlainBox(this.font, this.left + 12, this.top + 36, 296, 18, Component.literal("Player name"));
        this.playerBox.setMaxLength(32);
        this.playerBox.setValue(string);
        this.nickBox = new PlainBox(this.font, this.left + 12, this.top + 76, 296, 18, Component.literal("Custom display name"));
        this.nickBox.setMaxLength(48);
        this.nickBox.setValue(string2);
        this.playerBox.setFocused(true);
        this.nickBox.setFocused(false);
        this.buttons.clear();
        Btn btn = new Btn(this.left + 12, this.top + 100, 150, 18, () -> "Polychromatic: " + (this.rainbow ? "ON" : "OFF"), () -> {
            this.rainbow = !this.rainbow;
        });
        btn.rainbowWhen = () -> this.rainbow;
        this.buttons.add(btn);
        this.buttons.add(new Btn(this.left + 168, this.top + 100, 68, 18, () -> "Save", this::save));
        this.buttons.add(new Btn(this.left + 242, this.top + 100, 66, 18, () -> "Remove", this::removeCurrent));
        this.buttons.add(new Btn(this.left + 50, this.top + 146, 14, 14, () -> "-", () -> NickManager.setSpeed(NickManager.speed - 0.1)));
        this.buttons.add(new Btn(this.left + 100, this.top + 146, 14, 14, () -> "+", () -> NickManager.setSpeed(NickManager.speed + 0.1)));
        this.buttons.add(new Btn(this.left + 226, this.top + 146, 14, 14, () -> "-", () -> NickManager.setSaturation(NickManager.saturation - 0.05)));
        this.buttons.add(new Btn(this.left + 278, this.top + 146, 14, 14, () -> "+", () -> NickManager.setSaturation(NickManager.saturation + 0.05)));
        this.buttons.add(new Btn(this.left + 160 - 40, this.top + 358 - 24, 80, 18, () -> "Done", this::onClose));
        LevelUi.addButtons(this);
    }

    private static boolean validName(String string) {
        return string.matches("[A-Za-z0-9_.]{1,32}");
    }

    private void save() {
        String string = this.playerBox.getValue().trim();
        String string2 = this.nickBox.getValue().trim();
        if (!NickScreen.validName(string)) {
            this.setStatus("Enter a valid player name (letters, digits, _)", -43691);
        } else if (string2.isEmpty() && !this.rainbow) {
            this.setStatus("Type a custom name and/or enable Polychromatic", -43691);
        } else {
            NickManager.set(string, string2, this.rainbow);
            this.setStatus("Saved " + string, -11141291);
        }
    }

    private void removeCurrent() {
        String string = this.playerBox.getValue().trim();
        if (NickManager.remove(string)) {
            this.setStatus("Removed " + string, -11141291);
        } else {
            this.setStatus("No saved entry for \"" + string + "\"", -43691);
        }
    }

    private void load(NickEntry nickEntry) {
        this.playerBox.setValue(nickEntry.player);
        this.nickBox.setValue(nickEntry.nick);
        this.rainbow = nickEntry.rainbow;
        this.setStatus("Editing " + nickEntry.player, -5592406);
    }

    private void setStatus(String string, int n) {
        this.status = string;
        this.statusColor = n;
    }

    private void text(GuiGraphicsExtractor guiGraphicsExtractor, String string, int n, int n2, int n3) {
        guiGraphicsExtractor.text(this.font, string, n, n2, n3, true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        int n3;
        int n4;
        Object object;
        long l = System.currentTimeMillis();
        guiGraphicsExtractor.fill(this.left - 1, this.top - 1, this.left + 320 + 1, this.top + 358 + 1, -16777216);
        guiGraphicsExtractor.fill(this.left, this.top, this.left + 320, this.top + 358, -266330074);
        for (int i = 0; i < 320; i += 4) {
            int n5 = Rainbow.color(l, NickManager.speed, NickManager.saturation, i, 0);
            guiGraphicsExtractor.fill(this.left + i, this.top, Math.min(this.left + i + 4, this.left + 320), this.top + 2, 0xFF000000 | n5);
        }
        String string = "hael9";
        guiGraphicsExtractor.text(this.font, TextReplacer.rainbowText(string), this.left + (320 - this.font.width(string)) / 2, this.top + 8, -1, true);
        this.text(guiGraphicsExtractor, "Player name", this.left + 12, this.top + 26, -5592406);
        this.text(guiGraphicsExtractor, "Custom display name  (optional - supports &c colour codes)", this.left + 12, this.top + 66, -5592406);
        this.playerBox.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        this.nickBox.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        for (Btn object22 : this.buttons) {
            boolean string3 = object22.hit(n, n2);
            guiGraphicsExtractor.fill(object22.x - 1, object22.y - 1, object22.x + object22.w + 1, object22.y + object22.h + 1, -16777216);
            guiGraphicsExtractor.fill(object22.x, object22.y, object22.x + object22.w, object22.y + object22.h, string3 ? -11908520 : -13421763);
            object = object22.label.get();
            n4 = object22.x + (object22.w - this.font.width((String)object)) / 2;
            n3 = object22.y + (object22.h - 8) / 2;
            if (object22.rainbowWhen.get().booleanValue()) {
                guiGraphicsExtractor.text(this.font, TextReplacer.rainbowText((String)object), n4, n3, -1, true);
                continue;
            }
            this.text(guiGraphicsExtractor, (String)object, n4, n3, -1);
        }
        String string2 = this.playerBox.getValue().trim();
        this.text(guiGraphicsExtractor, "Preview:", this.left + 12, this.top + 126, -5592406);
        Object object2 = string2.isEmpty() ? "Player" : string2;
        String string3 = this.nickBox.getValue().trim();
        guiGraphicsExtractor.text(this.font, TextReplacer.preview((String)object2, string3, this.rainbow), this.left + 12 + this.font.width("Preview: "), this.top + 126, -1, true);
        this.text(guiGraphicsExtractor, "Speed", this.left + 12, this.top + 149, -5592406);
        this.text(guiGraphicsExtractor, String.format(Locale.ROOT, "%.1f", NickManager.speed), this.left + 68, this.top + 149, -1);
        this.text(guiGraphicsExtractor, "Saturation", this.left + 168, this.top + 149, -5592406);
        this.text(guiGraphicsExtractor, String.format(Locale.ROOT, "%.2f", NickManager.saturation), this.left + 244, this.top + 149, -1);
        this.text(guiGraphicsExtractor, "Saved players  (click to edit, x to delete)", this.left + 12, this.top + 246, -5592406);
        List<NickEntry> entries = NickManager.list();
        this.listScroll = Math.max(0, Math.min(this.listScroll, Math.max(0, entries.size() - 4)));
        n4 = this.top + 258;
        if (entries.isEmpty()) {
            this.text(guiGraphicsExtractor, "Nothing saved yet.", this.left + 12, n4 + 2, -8947849);
        }
        for (n3 = 0; n3 < 4 && this.listScroll + n3 < entries.size(); ++n3) {
            boolean bl;
            NickEntry nickEntry = entries.get(this.listScroll + n3);
            int n5 = n4 + n3 * 13;
            boolean bl2 = bl = n >= this.left + 12 && n < this.left + 320 - 12 && n2 >= n5 && n2 < n5 + 13 - 1;
            if (bl) {
                guiGraphicsExtractor.fill(this.left + 12, n5, this.left + 320 - 12, n5 + 13 - 1, 0x40FFFFFF);
            }
            String string4 = nickEntry.player + "  ->  ";
            this.text(guiGraphicsExtractor, string4, this.left + 16, n5 + 2, -1);
            guiGraphicsExtractor.text(this.font, TextReplacer.preview(nickEntry.player, nickEntry.nick, nickEntry.rainbow), this.left + 16 + this.font.width(string4), n5 + 2, -1, true);
            this.text(guiGraphicsExtractor, "x", this.left + 320 - 20, n5 + 2, bl ? -43691 : -6710887);
        }
        if (entries.size() > 4) {
            this.text(guiGraphicsExtractor, this.listScroll + 1 + "-" + Math.min(entries.size(), this.listScroll + 4) + " / " + entries.size(), this.left + 320 - 62, this.top + 246, -8947849);
        }
        if (!this.status.isEmpty()) {
            this.text(guiGraphicsExtractor, this.status, this.left + (320 - this.font.width(this.status)) / 2, this.top + 358 - 36, this.statusColor);
        }
        super.extractRenderState(guiGraphicsExtractor, n, n2, f);
        this.text(guiGraphicsExtractor, "Hide levels:", this.left + 12, this.top + 172, -5592406);
        this.text(guiGraphicsExtractor, "Nametag tweaks:", this.left + 12, this.top + 215, -5592406);
    }

    private static boolean inside(EditBox editBox, double d, double d2) {
        return d >= (double)editBox.getX() && d < (double)(editBox.getX() + editBox.getWidth()) && d2 >= (double)editBox.getY() && d2 < (double)(editBox.getY() + editBox.getHeight());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        int n;
        double d = mouseButtonEvent.x();
        double d2 = mouseButtonEvent.y();
        if (mouseButtonEvent.button() == 1) {
            for (Btn btn : this.buttons) {
                if (!btn.hit(d, d2)) continue;
                btn.action.run();
                return true;
            }
            List<NickEntry> list = NickManager.list();
            n = this.top + 258;
            for (int i = 0; i < 4 && this.listScroll + i < list.size(); ++i) {
                int n2 = n + i * 13;
                if (!(d >= (double)(this.left + 12)) || !(d < (double)(this.left + 320 - 12)) || !(d2 >= (double)n2) || !(d2 < (double)(n2 + 13 - 1))) continue;
                NickEntry nickEntry = (NickEntry)list.get(this.listScroll + i);
                if (d >= (double)(this.left + 320 - 26)) {
                    NickManager.remove(nickEntry.player);
                    this.setStatus("Removed " + nickEntry.player, -11141291);
                } else {
                    this.load(nickEntry);
                }
                return true;
            }
        }
        boolean bl2 = NickScreen.inside(this.playerBox, d, d2);
        boolean nickFocused = NickScreen.inside(this.nickBox, d, d2);
        this.playerBox.setFocused(bl2);
        this.nickBox.setFocused(nickFocused);
        if (bl2) {
            this.playerBox.onClick(mouseButtonEvent, bl);
        }
        if (nickFocused) {
            this.nickBox.onClick(mouseButtonEvent, bl);
        }
        if (bl2 || nickFocused) {
            return true;
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (d2 >= (double)(this.top + 244) && d2 < (double)(this.top + 314)) {
            this.listScroll -= (int)Math.signum(d4);
            return true;
        }
        return super.mouseScrolled(d, d2, d3, d4);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        int n = keyEvent.key();
        if (n == 40 || n == 88) {
            this.save();
            return true;
        }
        if (n == 43) {
            boolean bl = this.playerBox.isFocused();
            this.playerBox.setFocused(!bl);
            this.nickBox.setFocused(bl);
            return true;
        }
        if (this.playerBox.isFocused() && this.playerBox.keyPressed(keyEvent)) {
            return true;
        }
        if (this.nickBox.isFocused() && this.nickBox.keyPressed(keyEvent)) {
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.playerBox.isFocused() && this.playerBox.charTyped(characterEvent)) {
            return true;
        }
        if (this.nickBox.isFocused() && this.nickBox.charTyped(characterEvent)) {
            return true;
        }
        return super.charTyped(characterEvent);
    }

    private static final class PlainBox
    extends EditBox {
        PlainBox(Font font, int n, int n2, int n3, int n4, Component component) {
            super(font, n, n2, n3, n4, component);
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
            super.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        }
    }

    private static final class Btn {
        final int x;
        final int y;
        final int w;
        final int h;
        final Supplier<String> label;
        final Runnable action;
        Supplier<Boolean> rainbowWhen = () -> false;

        Btn(int n, int n2, int n3, int n4, Supplier<String> supplier, Runnable runnable) {
            this.x = n;
            this.y = n2;
            this.w = n3;
            this.h = n4;
            this.label = supplier;
            this.action = runnable;
        }

        boolean hit(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}

