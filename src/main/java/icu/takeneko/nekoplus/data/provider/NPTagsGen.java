package icu.takeneko.nekoplus.data.provider;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class NPTagsGen {
    public static final List<TagKey<Block>> IRON_PICKAXE_MINEABLE = List.of(
        BlockTags.INCORRECT_FOR_WOODEN_TOOL,
        BlockTags.INCORRECT_FOR_GOLD_TOOL,
        BlockTags.INCORRECT_FOR_STONE_TOOL,
        BlockTags.NEEDS_IRON_TOOL,
        BlockTags.MINEABLE_WITH_PICKAXE,
        ModBlockTags.HAMMER_REMOVABLE
    );

    private static ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    public static void setupBlockTags(RegistrumTagsProvider<Block> provider) {
        ironPickaxeMineableBlocks(
            provider,
            List.of(
                NPBlocks.DEEPSLATE_NICKEL_ORE,
                NPBlocks.RAW_NICKEL_BLOCK,
                NPBlocks.NICKEL_BLOCK,
                NPBlocks.PARTICLE_STABILIZER,
                NPBlocks.TITANIUM_ALLOY_BLOCK,
                NPBlocks.ROYAL_STEEL_CASING,
                NPBlocks.STELLAR_ENGINE,
                NPBlocks.TARDIS,
                NPBlocks.NETHERITE_SCRAP_BLOCK,
                NPBlocks.TITANIUM_ALLOY_ANVIL,
                NPBlocks.CUT_TITANIUM_ALLOY_BLOCK,
                NPBlocks.CUT_TITANIUM_ALLOY_SLAB,
                NPBlocks.CUT_TITANIUM_ALLOY_STAIR,
                NPBlocks.BLAST_CRYSTAL,
                NPBlocks.BATTERY,
                NPBlocks.HUGE_BATTERY
            )
        );

        wrenchableBlocks(
            provider,
            List.of(
                NPBlocks.PARTICLE_STABILIZER,
                NPBlocks.ROYAL_STEEL_CASING,
                NPBlocks.STELLAR_ENGINE,
                NPBlocks.TARDIS,
                NPBlocks.HIGH_ENERGY_LASER,
                NPBlocks.TITANIUM_ALLOY_ANVIL,
                NPBlocks.BLAST_CRYSTAL,
                NPBlocks.BATTERY,
                NPBlocks.HUGE_BATTERY
            )
        );

        tag(
            provider,
            ModBlockTags.OVERSEER_BASE,
            List.of(NPBlocks.ROYAL_STEEL_CASING)
        );

        provider.addTag(NPTags.Blocks.NESTED_SHULKER_BLOCK)
            .addOptional(ResourceLocation.fromNamespaceAndPath("anvilcraft", "nesting_shulker_box"))
            .addOptional(ResourceLocation.fromNamespaceAndPath("anvilcraft", "over_nesting_shulker_box"))
            .addOptional(ResourceLocation.fromNamespaceAndPath("anvilcraft", "supercritical_nesting_shulker_box"));

        tag(
            provider,
            ModBlockTags.LASER_CAN_PASS_THROUGH,
            List.of(ModBlocks.SPECTRAL_ANVIL)
        );

        provider.addTag(NPTags.Blocks.LIGHTWEIGHT_BLOCK)
            .add(key(Blocks.SLIME_BLOCK))
            .add(key(Blocks.HONEY_BLOCK))
            .add(key(Blocks.SCAFFOLDING))
            .addTag(BlockTags.LEAVES);
    }

    public static void ironPickaxeMineableBlocks(
        RegistrumTagsProvider<Block> provider,
        List<Holder<Block>> holders
    ) {
        for (TagKey<Block> tagKey : IRON_PICKAXE_MINEABLE) {
            tag(provider, tagKey, holders);
        }
    }

    public static void wrenchableBlocks(
        RegistrumTagsProvider<Block> provider,
        List<Holder<Block>> holders
    ) {
        tag(provider, ModBlockTags.HAMMER_REMOVABLE, holders);
    }

    public static void tag(
        RegistrumTagsProvider<Block> provider,
        TagKey<Block> tagKey,
        List<Holder<Block>> holders
    ) {
        TagsProvider.TagAppender<Block> appender = provider.addTag(tagKey);
        for (Holder<Block> holder : holders) {
            ResourceKey<Block> resourceKey = holder.getKey();
            if (resourceKey != null) {
                appender.add(resourceKey);
            }
        }
    }

    public static class BiomesProvider extends TagsProvider<Biome> {
        public BiomesProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
        ) {
            super(
                output,
                Registries.BIOME,
                lookupProvider,
                NekoPlus.MODID,
                existingFileHelper
            );
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            this.tag(NPTags.Biomes.HAS_RUIN)
                .addTag(BiomeTags.IS_OVERWORLD);
        }
    }
}
