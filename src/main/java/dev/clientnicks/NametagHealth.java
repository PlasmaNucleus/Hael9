package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Removes the client render-state health line, never the server score or name. */
public final class NametagHealth {
    private NametagHealth() {}

    public static void filter(LivingEntity entity, LivingEntityRenderState state) {
        if (state.scoreText == null || !(entity instanceof Player)
                || !VisualSettings.get("hideNametagHealth")) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (client.options.getCameraType().isFirstPerson() && !AddonOptions.yes("healthFirstPerson")) return;
        if (!AddonOptions.yes(entity == client.player ? "healthSelf" : "healthOthers")) return;
        state.scoreText = null;
    }
}
