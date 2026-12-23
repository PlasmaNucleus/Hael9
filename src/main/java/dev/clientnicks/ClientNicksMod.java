package dev.clientnicks;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.clientnicks.NickManager;
import dev.clientnicks.VisualsScreen;
import dev.clientnicks.terminals.TerminalSimMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ClientNicksMod
implements ClientModInitializer {
    public static final String MOD_ID = "clientnicks";
    private static volatile boolean openRequested;
    private static volatile boolean simulatorRequested;

    public void onInitializeClient() {
        NickManager.load();
        Hael9Keys.install();
        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> Hael9Keys.migrateLegacy());
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, commandBuildContext) -> {
            for (String string : new String[]{"hael9", "displayname"}) {
                commandDispatcher.register((LiteralArgumentBuilder)ClientCommands.literal((String)string).executes(commandContext -> {
                    openRequested = true;
                    return 1;
                }).then(ClientCommands.literal("termsim").executes(commandContext -> {
                    simulatorRequested = true;
                    return 1;
                })));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (openRequested) {
                openRequested = false;
                minecraft.gui.setScreen(new VisualsScreen());
            }
            if (simulatorRequested) {
                simulatorRequested = false;
                minecraft.gui.setScreen(new TerminalSimMenu(null));
            }
        });
        Hael9Events.install();
    }
}

