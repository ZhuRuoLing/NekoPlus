package icu.takeneko.nekoplus.mixin.ageratum;

import dev.anvilcraft.lib.v2.rendering.preview.ViewportCameraRig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(
    targets = "dev.anvilcraft.resource.ageratum.client.feat.markdown.component.extend.MDNBTStructureComponent",
    remap = false
)
public interface MDNBTStructureComponentAccessor {
    @Accessor("cameraRig")
    ViewportCameraRig nekoPlus$getCameraRig();
}
