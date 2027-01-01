package icu.takeneko.nekoplus.foundation.item.module.impl;

import com.mojang.serialization.MapCodec;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPDataComponents;
import icu.takeneko.nekoplus.all.NPItems;
import icu.takeneko.nekoplus.foundation.item.module.NPEnhancementModule;
import icu.takeneko.nekoplus.foundation.item.module.type.GenericEnhancementModuleType;
import icu.takeneko.nekoplus.foundation.item.module.type.NPEnhancementModuleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public class MechanicalHeartModule implements NPEnhancementModule {
    public static final MechanicalHeartModule INSTANCE = new MechanicalHeartModule();

    public static final ResourceLocation NAME = NekoPlus.location("mechanical_heart");

    public static final MapCodec<MechanicalHeartModule> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, MechanicalHeartModule> STREAM_CODEC = StreamCodec.unit(
        INSTANCE
    );

    public static final GenericEnhancementModuleType<MechanicalHeartModule> TYPE = NPEnhancementModuleType.generic(
        NAME,
        MAP_CODEC,
        STREAM_CODEC,
        () -> INSTANCE,
        NPItems.MECHANICAL_HEART_MODULE,
        EquipmentSlotGroup.CHEST,
        5
    );

    @Override
    public void inventoryTick(Player player, ItemStack itemStack) {
    }

    @Override
    public void applyAttributeModifier(ItemAttributeModifierEvent event) {
        List<NPEnhancementModule> moduleList = event.getItemStack().get(NPDataComponents.ENHANCEMENT_MODULE);
        if (moduleList == null) return;
        float base = 1f;
        for (NPEnhancementModule module : moduleList) {
            if (module instanceof MechanicalHeartModule) {
                base *= 1.3f;
            }
        }
        event.addModifier(
            Attributes.MAX_HEALTH,
            new AttributeModifier(NAME, base - 1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
            EquipmentSlotGroup.CHEST
        );
    }

    @Override
    public Component name() {
        return Component.translatable("item.nekoplus.mechanical_heart_module");
    }

    @Override
    public List<Component> tooltip() {
        return List.of(
            Component.translatable("tooltip.nekoplus.mechanical_heart.desc")
        );
    }

    @Override
    public NPEnhancementModuleType<?> getType() {
        return TYPE;
    }
}
