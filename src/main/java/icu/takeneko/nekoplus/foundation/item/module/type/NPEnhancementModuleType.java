package icu.takeneko.nekoplus.foundation.item.module.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import icu.takeneko.nekoplus.all.NPRegistries;
import icu.takeneko.nekoplus.foundation.item.module.NPEnhancementModule;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public interface NPEnhancementModuleType<T extends NPEnhancementModule> {
    Codec<NPEnhancementModuleType<?>> CODEC = Codec.lazyInitialized(
        () -> NPRegistries.getEnhancementModuleTypeRegistry().byNameCodec()
    );

    StreamCodec<RegistryFriendlyByteBuf, NPEnhancementModuleType<?>> STREAM_CODEC = ByteBufCodecs.registry(
        NPRegistries.ENHANCEMENT_MODULE_TYPE_KEY
    );

    ResourceLocation name();

    MapCodec<T> codec();

    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();

    NPEnhancementModule.Factory<T> factory();

    boolean appliesTo(ItemStack itemStack);

    void postAssemble(ItemStack itemStack);

    Holder<Item> itemHolder();

    List<EquipmentSlotGroup> applicableItemSlots();

    int installationLimit();

    static <T1 extends NPEnhancementModule> GenericEnhancementModuleType<T1> generic(
        ResourceLocation name,
        MapCodec<T1> codec,
        StreamCodec<RegistryFriendlyByteBuf, T1> streamCodec,
        NPEnhancementModule.Factory<T1> factory,
        Holder<Item> itemHolder,
        EquipmentSlotGroup slotGroup
    ) {
        return new GenericEnhancementModuleType<>(
            name,
            codec,
            streamCodec,
            factory,
            itemHolder,
            List.of(slotGroup),
            1
        );
    }

    static <T1 extends NPEnhancementModule> GenericEnhancementModuleType<T1> generic(
        ResourceLocation name,
        MapCodec<T1> codec,
        StreamCodec<RegistryFriendlyByteBuf, T1> streamCodec,
        NPEnhancementModule.Factory<T1> factory,
        Holder<Item> itemHolder,
        EquipmentSlotGroup slotGroup,
        int installationLimit
    ) {
        return new GenericEnhancementModuleType<>(
            name,
            codec,
            streamCodec,
            factory,
            itemHolder,
            List.of(slotGroup),
            installationLimit
        );
    }
}
