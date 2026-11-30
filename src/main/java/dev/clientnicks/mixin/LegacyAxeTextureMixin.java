package dev.clientnicks.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import dev.clientnicks.*;
@Mixin(targets="net.minecraft.client.renderer.texture.atlas.sources.SingleFile")
public abstract class LegacyAxeTextureMixin {
    @Redirect(method="run",at=@At(value="INVOKE",target="Lnet/minecraft/server/packs/resources/ResourceManager;getResource(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;"),require=1)
    private java.util.Optional<net.minecraft.server.packs.resources.Resource> hael9$axeTexture(
            net.minecraft.server.packs.resources.ResourceManager manager, net.minecraft.resources.Identifier file) {
        return LegacyAxes.texture(manager,file);
    }
}
