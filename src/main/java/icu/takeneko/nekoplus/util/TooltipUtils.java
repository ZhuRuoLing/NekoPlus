package icu.takeneko.nekoplus.util;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

public class TooltipUtils {
    public static Component indentListHeader(Component content) {
        return Component.translatable("tooltip.format.indent_list", content);
    }

    public static MutableComponent indent(Component content) {
        return Component.translatable("tooltip.format.indent", content);
    }

    public static MutableComponent itemAtlasSprite(Holder<Item> item, int padding) {
        return Component.empty();
    }

    public static MutableComponent itemAtlasSprite(Holder<Item> item) {
        return Component.empty();
    }

    public static MutableComponent itemAtlasSprite(Item item) {
        return Component.empty();
    }
}
