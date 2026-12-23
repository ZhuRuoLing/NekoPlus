package icu.takeneko.nekoplus.foundation.client.ui;

import dev.anvilcraft.lib.v2.font.AnvilLibFont;
import dev.anvilcraft.lib.v2.font.sdf.SdfTextMetrics;
import icu.takeneko.nekoplus.NekoPlus;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public final class AnvilLibGlyphSource implements GlyphSource {
    public static final Identifier ID = NekoPlus.location("anvillib");

    private final int lineHeight;
    private final Int2ObjectOpenHashMap<AnvilLibBakedGlyph> glyphs = new Int2ObjectOpenHashMap<>();
    private @Nullable String fontName;
    private @Nullable SdfTextMetrics metrics;

    public AnvilLibGlyphSource(int lineHeight) {
        this.lineHeight = lineHeight;
    }

    @Override
    public BakedGlyph getGlyph(int codePoint) {
        String name = AnvilLibFont.CONFIG.getFont();
        SdfTextMetrics current = this.metrics;
        if (current == null || !Objects.equals(name, this.fontName)) {
            current = new SdfTextMetrics(AnvilLibFont.getSelectFont(), this.lineHeight);
            this.metrics = current;
            this.fontName = name;
            this.glyphs.clear();
        }
        SdfTextMetrics selected = current;
        return this.glyphs.computeIfAbsent(codePoint, cp -> new AnvilLibBakedGlyph(selected, cp));
    }

    @Override
    public BakedGlyph getRandomGlyph(RandomSource random, int targetWidth) {
        int start = random.nextInt(94);
        BakedGlyph closest = getGlyph('!');
        int distance = Integer.MAX_VALUE;
        for (int i = 0; i < 94; ++i) {
            BakedGlyph candidate = getGlyph('!' + (start + i) % 94);
            int delta = Math.abs(Mth.ceil(candidate.info().getAdvance()) - targetWidth);
            if (delta == 0) return candidate;
            if (delta < distance) {
                closest = candidate;
                distance = delta;
            }
        }
        return closest;
    }
}
