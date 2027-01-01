package icu.takeneko.nekoplus.foundation.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface NPHasTooltip {

    boolean hasDetailTooltip(ItemStack itemStack);

    boolean hasInformationTooltip(ItemStack itemStack);

    boolean onDetailTooltip(ItemStack itemStack, List<Component> tooltips);

    boolean onInformationTooltip(ItemStack itemStack, List<Component> tooltips);
}
