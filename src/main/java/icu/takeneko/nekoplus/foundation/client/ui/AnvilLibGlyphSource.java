package icu.takeneko.nekoplus.foundation.client.ui;

import dev.anvilcraft.lib.v2.font.mixin.FontAccessor;
import dev.anvilcraft.lib.v2.font.sdf.SdfGuiFont;
import icu.takeneko.nekoplus.NekoPlus;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class AnvilLibGlyphSource {
    public static final ResourceLocation ID = NekoPlus.location("anvillib");

    private AnvilLibGlyphSource() {
    }

    public static FontSet createFontSet() {
        Font sdfFont = SdfGuiFont.createForSelected();
        return ((FontAccessor) sdfFont).anvillib$fonts().apply(Style.DEFAULT_FONT);
    }
}
