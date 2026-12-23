package dev.clientnicks;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.clientnicks.NickManager;
import dev.clientnicks.VisualsScreen;
import dev.clientnicks.terminals.TerminalSimMenu;
import dev.clientnicks.terminals.TerminalType;
import java.util.Locale;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.Screen;

public final class ClientNicksMod
implements ClientModInitializer {
    public static final String MOD_ID = "clientnicks";
    /** A screen to open on the next tick, because the chat closes itself after running a command. */
    private static volatile Supplier<Screen> requested;

    public void onInitializeClient() {
        NickManager.load();
        Hael9Keys.install();
        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> Hael9Keys.migrateLegacy());
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, commandBuildContext) -> {
            for (String string : new String[]{"hael9", "displayname"}) {
                // "/hael9 termsim" opens the terminal simulator's menu, and "/hael9 termsim numbers" one terminal.
                var simulator = ClientCommands.literal("termsim").executes(commandContext -> request(() -> new TerminalSimMenu(null)))
                        .then(ClientCommands.literal("random").executes(commandContext -> request(() -> TerminalSimMenu.play(null))));
                for (TerminalType type : TerminalType.values()) {
                    String name = type.label.replace(" ", "").toLowerCase(Locale.ROOT);
                    simulator.then(ClientCommands.literal(name).executes(commandContext -> request(() -> TerminalSimMenu.play(type))));
                }
                commandDispatcher.register((LiteralArgumentBuilder)ClientCommands.literal((String)string)
                        .executes(commandContext -> request(VisualsScreen::new)).then(simulator));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            Supplier<Screen> screen = requested;
            if (screen != null) {
                requested = null;
                minecraft.gui.setScreen(screen.get());
            }
        });
        Hael9Events.install();
    }

    private static int request(Supplier<Screen> screen) {
        requested = screen;
        return 1;
    }
}

