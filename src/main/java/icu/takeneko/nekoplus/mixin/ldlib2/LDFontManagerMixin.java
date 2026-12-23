package icu.takeneko.nekoplus.mixin.ldlib2;

import com.lowdragmc.lowdraglib2.client.font.LDFontManager;
import icu.takeneko.nekoplus.foundation.client.ui.AnvilLibGlyphSource;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LDFontManager.class)
public abstract class LDFontManagerMixin {
    @Shadow
    public abstract Font font();

    @Unique
    private @Nullable GlyphSource nekoplus$anvilLibGlyphs;

    @Inject(
        method = "glyphs",
        at = @At("HEAD"),
        cancellable = true
    )
    private void nekoplus$selectAnvilLibGlyphs(FontDescription description, CallbackInfoReturnable<GlyphSource> cir) {
        if (description instanceof FontDescription.Resource(Identifier id)
            && AnvilLibGlyphSource.ID.equals(id)
        ) {
            if (this.nekoplus$anvilLibGlyphs == null) {
                this.nekoplus$anvilLibGlyphs = new AnvilLibGlyphSource(font().lineHeight);
            }
            cir.setReturnValue(this.nekoplus$anvilLibGlyphs);
        }
    }
}
