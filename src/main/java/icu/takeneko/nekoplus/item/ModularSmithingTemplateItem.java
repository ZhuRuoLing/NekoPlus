package icu.takeneko.nekoplus.item;

import icu.takeneko.nekoplus.NekoPlus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public class ModularSmithingTemplateItem extends SmithingTemplateItem {
    private static final ResourceLocation EMPTY_SLOT_HELMET =
        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet");
    private static final ResourceLocation EMPTY_SLOT_CHESTPLATE =
        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate");
    private static final ResourceLocation EMPTY_SLOT_LEGGINGS =
        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings");
    private static final ResourceLocation EMPTY_SLOT_BOOTS =
        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots");
    private static final ResourceLocation EMPTY_SLOT_HOE =
        ResourceLocation.withDefaultNamespace("item/empty_slot_hoe");
    private static final ResourceLocation EMPTY_SLOT_AXE =
        ResourceLocation.withDefaultNamespace("item/empty_slot_axe");
    private static final ResourceLocation EMPTY_SLOT_SWORD =
        ResourceLocation.withDefaultNamespace("item/empty_slot_sword");
    private static final ResourceLocation EMPTY_SLOT_SHOVEL =
        ResourceLocation.withDefaultNamespace("item/empty_slot_shovel");
    private static final ResourceLocation EMPTY_SLOT_PICKAXE =
        ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe");
    public static final ResourceLocation EMPTY_SLOT_PROCESSOR =
        NekoPlus.location("item/empty_slot_processor");

    public ModularSmithingTemplateItem(Properties properties) {
        super(
            Component.translatable("tooltip.nekoplus.modular_enhancement_template.applies_to")
                .withStyle(ChatFormatting.BLUE),
            Component.translatable("item.nekoplus.advanced_processor")
                .withStyle(ChatFormatting.BLUE),
            Component.translatable("item.nekoplus.modular_enhancement_template")
                .withStyle(ChatFormatting.GRAY),
            Component.translatable("tooltip.nekoplus.modular_enhancement_template.base_slot_description"),
            Component.translatable("tooltip.nekoplus.modular_enhancement_template.additions_slot_description"),
            List.of(
                EMPTY_SLOT_HELMET,
                EMPTY_SLOT_CHESTPLATE,
                EMPTY_SLOT_LEGGINGS,
                EMPTY_SLOT_BOOTS,
                EMPTY_SLOT_HOE,
                EMPTY_SLOT_AXE,
                EMPTY_SLOT_SWORD,
                EMPTY_SLOT_SHOVEL,
                EMPTY_SLOT_PICKAXE
            ),
            List.of(EMPTY_SLOT_PROCESSOR)
        );
    }

    @Override
    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }
}
