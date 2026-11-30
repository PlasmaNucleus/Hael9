package dev.clientnicks.mixin;

import dev.clientnicks.LevelSettings;
import dev.clientnicks.NametagHealth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.client.renderer.entity.LivingEntityRenderer"})
public abstract class EntityNametagMixin {
    @Inject(method={"extractNameTags(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"}, at={@At(value="RETURN")})
    private void hael9$nametag(LivingEntity livingEntity, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo callbackInfo) {
        Minecraft minecraft = Minecraft.getInstance();
        if (LevelSettings.showOwnNametag && minecraft.player != null && livingEntity == minecraft.player && !minecraft.options.getCameraType().isFirstPerson() && !minecraft.gui.hud.isHidden()) {
            livingEntityRenderState.nameTag = livingEntity.getDisplayName();
            livingEntityRenderState.nameTagAttachment = livingEntity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, livingEntity.getYRot(f));
        }
        LevelSettings.stripNametag(livingEntityRenderState);
        NametagHealth.filter(livingEntity, livingEntityRenderState);
    }
}

