package dev.clientnicks;

import dev.clientnicks.CommandBindings;
import dev.clientnicks.MouseInputBridge;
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

public final class CommandEditorScreen
extends Screen {
    private final String group;
    private EditBox command;
    private int key = 0;
    private int px;
    private int py;
    private int offset;
    private boolean capturing;
    private String status = "";
    private final List<Hit> hits = new ArrayList<Hit>();

    public CommandEditorScreen(String string) {
        super(Component.literal("hael9 - Keybind Editor"));
        this.group = string;
    }

    @Override
    protected void init() {
        super.init();
        this.px = (this.width - 320) / 2;
        this.py = Math.max(2, (this.height - 248) / 2);
        this.command = new EditBox(this.font, this.px + 12, this.py + 63, 296, 19, Component.literal("Slash command"));
        this.command.setMaxLength(255);
        this.command.setValue("");
        this.command.setFocused(false);
    }

    private void fill(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, int n5) {
        guiGraphicsExtractor.fill(n, n2, n + n3, n2 + n4, n5);
    }

    private void txt(GuiGraphicsExtractor guiGraphicsExtractor, String string, int n, int n2, int n3) {
        guiGraphicsExtractor.text(this.font, string, n, n2, n3, true);
    }

    private void btn(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, int n5, String string) {
        this.fill(guiGraphicsExtractor, n, n2, n3, n4, -316130747);
        this.txt(guiGraphicsExtractor, string, n + (n3 - this.font.width(string)) / 2, n2 + (n4 - 8) / 2, -656644);
        this.hits.add(new Hit(n, n2, n3, n4, n5));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        this.hits.clear();
        this.fill(guiGraphicsExtractor, 0, 0, this.width, this.height, -2013265920);
        this.fill(guiGraphicsExtractor, this.px, this.py, 320, 248, -267380704);
        this.fill(guiGraphicsExtractor, this.px, this.py, 320, 2, -10037265);
        this.txt(guiGraphicsExtractor, "hael9 / " + this.group, this.px + 12, this.py + 10, -1115393);
        this.txt(guiGraphicsExtractor, "Press a key after selecting Capture Key", this.px + 12, this.py + 30, -6377797);
        this.btn(guiGraphicsExtractor, this.px + 12, this.py + 42, 141, 19, 0, (String)(this.capturing ? "Press any key..." : "Key: " + MouseInputBridge.display(this.key == 0 ? "None" : Integer.valueOf(this.key))));
        this.command.extractWidgetRenderState(guiGraphicsExtractor, n, n2, f);
        this.btn(guiGraphicsExtractor, this.px + 12, this.py + 92, 82, 20, 1, "Save");
        this.btn(guiGraphicsExtractor, this.px + 99, this.py + 92, 82, 20, 2, "Remove");
        this.btn(guiGraphicsExtractor, this.px + 253, this.py + 8, 55, 16, 3, "Done");
        this.txt(guiGraphicsExtractor, "Existing keybinds", this.px + 12, this.py + 123, -6377797);
        List<CommandBindings.Entry> list = CommandBindings.forGroup(this.group);
        this.offset = Math.max(0, Math.min(this.offset, Math.max(0, list.size() - 5)));
        for (int i = 0; i < 5 && i + this.offset < list.size(); ++i) {
            CommandBindings.Entry entry = list.get(i + this.offset);
            int n3 = this.py + 137 + i * 17;
            this.fill(guiGraphicsExtractor, this.px + 12, n3, 296, 16, -316395204);
            Object object = MouseInputBridge.format(entry.key(), entry.command());
            if (((String)object).length() > 48) {
                object = ((String)object).substring(0, 45) + "...";
            }
            this.txt(guiGraphicsExtractor, (String)object, this.px + 17, n3 + 4, -1115393);
            this.hits.add(new Hit(this.px + 12, n3, 296, 16, 100 + i));
        }
        this.txt(guiGraphicsExtractor, this.status, this.px + 12, this.py + 229, -3742482);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        if (MouseInputBridge.capture(this, mouseButtonEvent)) {
            return true;
        }
        if (mouseButtonEvent.button() == 1) {
            for (Hit hit : this.hits) {
                if (!hit.inside(mouseButtonEvent.x(), mouseButtonEvent.y())) continue;
                switch (hit.id()) {
                    case 0: {
                        this.capturing = true;
                        this.command.setFocused(false);
                        break;
                    }
                    case 1: {
                        if (this.key <= 0 || this.command.getValue().trim().isBlank()) {
                            this.status = "Choose a key and enter a command";
                            break;
                        }
                        CommandBindings.upsert(this.group, this.key, this.command.getValue());
                        this.status = "Saved key " + this.key;
                        break;
                    }
                    case 2: {
                        this.status = CommandBindings.remove(this.group, this.key) ? "Removed" : "Keybind not found";
                        break;
                    }
                    case 3: {
                        Minecraft.getInstance().gui.setScreen(new VisualsScreen(this.group.equals("commandKeybinds") || this.group.equals("wardrobeKeybinds") || this.group.equals("loadoutKeybinds") ? 1 : 0));
                        break;
                    }
                    default: {
                        int n = hit.id() - 100 + this.offset;
                        List<CommandBindings.Entry> list = CommandBindings.forGroup(this.group);
                        if (n < 0 || n >= list.size()) break;
                        CommandBindings.Entry entry = list.get(n);
                        this.key = entry.key();
                        this.command.setValue(entry.command());
                    }
                }
                return true;
            }
        }
        boolean bl2 = mouseButtonEvent.x() >= (double)(this.px + 12) && mouseButtonEvent.x() < (double)(this.px + 308) && mouseButtonEvent.y() >= (double)(this.py + 63) && mouseButtonEvent.y() < (double)(this.py + 82);
        this.command.setFocused(bl2);
        if (bl2) {
            this.command.onClick(mouseButtonEvent, bl);
            return true;
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (this.capturing) {
            if (keyEvent.key() != 0) {
                this.key = keyEvent.key();
                this.capturing = false;
                this.status = "Selected key " + this.key;
            }
            return true;
        }
        if (this.command.isFocused() && this.command.keyPressed(keyEvent)) {
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return this.command.isFocused() ? this.command.charTyped(characterEvent) : super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        int n = Math.max(0, CommandBindings.forGroup(this.group).size() - 5);
        this.offset = Math.max(0, Math.min(n, this.offset - (int)Math.signum(d4)));
        return true;
    }

    private record Hit(int x, int y, int w, int h, int id) {
        boolean inside(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}

