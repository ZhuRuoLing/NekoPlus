package icu.takeneko.nekoplus.foundation.item.module.type;

import com.mojang.serialization.MapCodec;
import icu.takeneko.nekoplus.foundation.item.module.NPEnhancementModule;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public record GenericEnhancementModuleType<T extends NPEnhancementModule>(
    ResourceLocation name,
    MapCodec<T> codec,
    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec,
    NPEnhancementModule.Factory<T> factory,
    Holder<Item> itemHolder,
    List<EquipmentSlotGroup> applicableItemSlots,
    int installationLimit
) implements NPEnhancementModuleType<T> {
    @Override
    public boolean appliesTo(ItemStack itemStack) {
        EquipmentSlot slot = itemStack.getEquipmentSlot();
        if (slot == null) {
            Equipable equipable = Equipable.get(itemStack);
            if (equipable != null) {
                slot = equipable.getEquipmentSlot();
            }
        }
        if (slot != null) {
            EquipmentSlot equipmentSlot = slot;
            return applicableItemSlots.stream().allMatch(it -> it.test(equipmentSlot));
        }
        return applicableItemSlots.contains(EquipmentSlotGroup.HAND)
            || applicableItemSlots.contains(EquipmentSlotGroup.MAINHAND)
            || applicableItemSlots.contains(EquipmentSlotGroup.OFFHAND);
    }

    @Override
    public void postAssemble(ItemStack itemStack) {
    }
}
