package icu.takeneko.nekoplus.mixin.ldlib2;

import com.lowdragmc.lowdraglib2.client.font.LDFontManager;
import icu.takeneko.nekoplus.foundation.client.ui.AnvilLibGlyphSource;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LDFontManager.class)
public abstract class LDFontManagerMixin {
    @Unique
    private @Nullable FontSet nekoplus$anvilLibFontSet;

    @Inject(
        method = "apply(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/gui/font/FontSet;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void nekoplus$selectAnvilLibFontSet(ResourceLocation id, CallbackInfoReturnable<FontSet> cir) {
        if (AnvilLibGlyphSource.ID.equals(id)) {
            if (this.nekoplus$anvilLibFontSet == null) {
                this.nekoplus$anvilLibFontSet = AnvilLibGlyphSource.createFontSet();
            }
            cir.setReturnValue(this.nekoplus$anvilLibFontSet);
        }
    }

    @Inject(method = "invalidate", at = @At("HEAD"))
    private void nekoplus$resetAnvilLibFontSet(CallbackInfo ci) {
        this.nekoplus$anvilLibFontSet = null;
    }
}
