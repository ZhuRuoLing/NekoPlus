package icu.takeneko.nekoplus.data.provider;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.entity.ModVillagerTradeTags;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"DataFlowIssue", "unchecked"})
public class NPTagsGen {

    @SuppressWarnings("rawtypes")
    public static final TagKey[] IRON_PICKAXE_MINEABLE = new TagKey[]{
        BlockTags.INCORRECT_FOR_WOODEN_TOOL,
        BlockTags.INCORRECT_FOR_GOLD_TOOL,
        BlockTags.INCORRECT_FOR_STONE_TOOL,
        BlockTags.NEEDS_IRON_TOOL,
        BlockTags.MINEABLE_WITH_PICKAXE,
        ModBlockTags.HAMMER_REMOVABLE
    };

    private static Identifier key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow().identifier();
    }

    private static Holder<Block> holder(Block block) {
        return block.builtInRegistryHolder();
    }

    public static void setupBlockTags(RegistrumTagsProvider<Block> provider) {
        ironPickaxeMineableBlock(
            provider,
            NPBlocks.DEEPSLATE_NICKEL_ORE,
            NPBlocks.RAW_NICKEL_BLOCK,
            NPBlocks.NICKEL_BLOCK,
            NPBlocks.PARTICLE_STABILIZER,
            NPBlocks.TITANIUM_ALLOY_BLOCK,
            NPBlocks.ROYAL_STEEL_CASING,
            NPBlocks.STELLAR_ENGINE,
            NPBlocks.TARDIS,
            NPBlocks.HIGH_ENERGY_LASER,
            NPBlocks.NETHERITE_SCRAP_BLOCK,
            NPBlocks.TITANIUM_ALLOY_ANVIL,
            NPBlocks.MINERAL_FOUNTAIN_PRESSURIZER,
            NPBlocks.CUT_TITANIUM_ALLOY_BLOCK,
            NPBlocks.CUT_TITANIUM_ALLOY_SLAB,
            NPBlocks.CUT_TITANIUM_ALLOY_STAIR,
            NPBlocks.BLAST_CRYSTAL,
            NPBlocks.BATTERY,
            NPBlocks.HUGE_BATTERY
        );

        wrenchableBlock(
            provider,
            NPBlocks.PARTICLE_STABILIZER,
            NPBlocks.ROYAL_STEEL_CASING,
            NPBlocks.STELLAR_ENGINE,
            NPBlocks.TARDIS,
            NPBlocks.HIGH_ENERGY_LASER,
            NPBlocks.TITANIUM_ALLOY_ANVIL,
            NPBlocks.BLAST_CRYSTAL,
            NPBlocks.BATTERY,
            NPBlocks.HUGE_BATTERY
        );

        tag(
            provider,
            ModBlockTags.OVERSEER_BASE,
            NPBlocks.ROYAL_STEEL_CASING
        );

        provider.rawBuilder(NPTags.Blocks.NESTED_SHULKER_BLOCK)
            .addOptionalElement(Identifier.fromNamespaceAndPath("anvilcraft", "nesting_shulker_box"))
            .addOptionalElement(Identifier.fromNamespaceAndPath("anvilcraft", "over_nesting_shulker_box"))
            .addOptionalElement(Identifier.fromNamespaceAndPath("anvilcraft", "supercritical_nesting_shulker_box"));

        tag(
            provider,
            ModBlockTags.LASER_CAN_PASS_THROUGH,
            ModBlocks.SPECTRAL_ANVIL
        );

        provider.rawBuilder(NPTags.Blocks.LIGHTWEIGHT_BLOCK)
            .addElement(key(Blocks.SLIME_BLOCK))
            .addElement(key(Blocks.HONEY_BLOCK))
            .addElement(key(Blocks.SCAFFOLDING))
            .addTag(BlockTags.LEAVES.location());

        provider.rawBuilder(NPTags.Blocks.STORAGE_BLOCKS_SULFUR).addElement(key(Blocks.SULFUR));
        provider.rawBuilder(Tags.BlockItems.STORAGE_BLOCKS.block()).addTag(NPTags.Blocks.STORAGE_BLOCKS_SULFUR.location());
    }

    public static void setupItemTags(RegistrumTagsProvider<Item> provider) {
        provider.rawBuilder(NPTags.Items.STORAGE_BLOCKS_SULFUR).addElement(BuiltInRegistries.ITEM.getKey(Items.SULFUR));
        provider.rawBuilder(Tags.BlockItems.STORAGE_BLOCKS.item()).addTag(NPTags.Items.STORAGE_BLOCKS_SULFUR.location());
    }

    public static void ironPickaxeMineableBlock(RegistrumTagsProvider<Block> provider, Holder<Block>... holder) {
        for (TagKey<Block> tagKey : IRON_PICKAXE_MINEABLE) {
            tag(provider, tagKey, holder);
        }
    }

    public static void wrenchableBlock(RegistrumTagsProvider<Block> provider, Holder<Block>... holder) {
        tag(provider, ModBlockTags.HAMMER_REMOVABLE, holder);
    }

    public static void tag(RegistrumTagsProvider<Block> provider, TagKey<Block> tagKey, Holder<Block>... holder) {
        TagBuilder tagBuilder = provider.rawBuilder(tagKey);
        for (Holder<Block> it : holder) {
            tagBuilder.addElement(it.key().identifier());
        }
    }

    public static class VillagerTradesProvider extends TagsProvider<VillagerTrade> {
        public VillagerTradesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, Registries.VILLAGER_TRADE, lookupProvider);
        }

        @Override
        protected void addTags(HolderLookup.@NonNull Provider registries) {
            this.tag(ModVillagerTradeTags.JEWELER_LEVEL_2).add(NPVillagerTrades.MODULAR_ENHANCEMENT_TEMPLATE);
        }
    }

    public static class BiomesProvider extends TagsProvider<Biome> {

        public BiomesProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider
        ) {
            super(output, Registries.BIOME, lookupProvider);
        }

        @Override
        protected void addTags(HolderLookup.@NonNull Provider registries) {
            this.tag(NPTags.Biomes.HAS_RUIN)
                .addTag(BiomeTags.IS_OVERWORLD);
        }
    }
}
