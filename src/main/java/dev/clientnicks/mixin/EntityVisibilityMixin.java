package dev.clientnicks.mixin;

import dev.clientnicks.MageSheepVisibility;
import dev.clientnicks.PlayerFilter;
import dev.clientnicks.RenderOptimizerHelper;
import dev.clientnicks.SkyblockContext;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EntityRenderer.class})
public abstract class EntityVisibilityMixin {
    @Inject(method={"shouldRender"}, at=@At(value="RETURN"), cancellable=true, require=0)
    private void hael9$visibility(Entity entity, Frustum frustum, double d, double d2, double d3, float f, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        LivingEntity livingEntity;
        if (MageSheepVisibility.hide(entity)) {
            callbackInfoReturnable.setReturnValue(Boolean.FALSE);
            return;
        }
        RenderOptimizerHelper.entity(entity, callbackInfoReturnable);
        if (!Boolean.TRUE.equals(callbackInfoReturnable.getReturnValue())) {
            return;
        }
        if (VisualSettings.get("hideDeadEntities") && entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).isDeadOrDying()) {
            callbackInfoReturnable.setReturnValue(false);
            return;
        }
        livingEntity = Minecraft.getInstance().player;
        if (livingEntity == null || livingEntity == entity) {
            return;
        }
        double d4 = entity.distanceToSqr(livingEntity);
        if (VisualSettings.get("hidePlayers") && PlayerFilter.realPlayer(entity)) {
            boolean bl;
            boolean bl2 = VisualSettings.get("hidePlayersDistance") && d4 <= Math.pow(VisualSettings.playerDistance(), 2.0);
            boolean bl3 = bl = VisualSettings.get("hael9_removed_dungeon_option") && SkyblockContext.isDungeon();
            if (bl2 || bl) {
                callbackInfoReturnable.setReturnValue(false);
                return;
            }
        }
        if (VisualSettings.get("renderOptimizer") && (VisualSettings.get("optimizerArmorStands") && entity instanceof ArmorStand && d4 > 1024.0 || VisualSettings.get("optimizerFallingBlocks") && entity instanceof FallingBlockEntity || VisualSettings.get("optimizerExperienceOrbs") && entity instanceof ExperienceOrb || VisualSettings.get("optimizerLightning") && entity instanceof LightningBolt)) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }
}

