package icu.takeneko.nekoplus.all;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;
import dev.dubhe.anvilcraft.block.decoration.InstructBlock;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.block.state.Cube323PartHalf;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.BlockCrushRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.StampingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.SuperHeatingRecipe;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.block.AnimatedItemDisplayTableBlock;
import icu.takeneko.nekoplus.block.BatteryBlock;
import icu.takeneko.nekoplus.block.BlastCrystalBlock;
import icu.takeneko.nekoplus.block.CatAnvilBlock;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import icu.takeneko.nekoplus.block.HugeBatteryBlock;
import icu.takeneko.nekoplus.block.MineralFountainPressurizerBlock;
import icu.takeneko.nekoplus.block.HighEnergyLaserBlock;
import icu.takeneko.nekoplus.block.NickelPressurePlateBlock;
import icu.takeneko.nekoplus.block.ParticleStabilizerBlock;
import icu.takeneko.nekoplus.block.ProgrammableLogicGateBlock;
import icu.takeneko.nekoplus.block.StellarEngineBlock;
import icu.takeneko.nekoplus.block.TardisBlock;
import icu.takeneko.nekoplus.block.FatAnvilBlock;
import icu.takeneko.nekoplus.block.property.Part3;
import icu.takeneko.nekoplus.data.NPBlockStateDispatches;
import icu.takeneko.nekoplus.foundation.block.NPSimpleMultiPartBlock;
import icu.takeneko.nekoplus.item.NPSimpleMultiPartBlockItem;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.DeferredSoundType;

public class NPBlocks {

    static {
        NekoPlus.REGISTRUM.defaultCreativeTab(NPCreativeTabs.TAB.getKey());
    }

    // The Cat Anvil

    public static final BlockEntry<CatAnvilBlock> CAT_ANVIL = NekoPlus.REGISTRUM
        .block("cat_anvil", CatAnvilBlock::new)
        .initialProperties(() -> Blocks.CAKE)
        .properties(p -> p
            .sound(new DeferredSoundType(
                1f,
                1f,
                NPSoundEvents.CAT_ANVIL_BREAK,
                NPSoundEvents.CAT_ANVIL_STEP,
                NPSoundEvents.CAT_ANVIL_PLACE,
                NPSoundEvents.CAT_ANVIL_HIT,
                NPSoundEvents.CAT_ANVIL_FALL
            ))
        ).tag(
            BlockTags.ANVIL,
            ModBlockTags.CANT_BROKEN_ANVIL,
            BlockTags.MINEABLE_WITH_PICKAXE
        )
        .blockstate(NPBlockStateDispatches::catAnvil)
        .item()
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.MISC, ctx.get())
                .pattern("ACC")
                .pattern("ABC")
                .pattern("AAC")
                .define('A', Items.YELLOW_DYE)
                .define('B', Items.ANVIL)
                .define('C', Items.WHITE_DYE)
                .unlockedBy(
                    "has_" + prov.safeName(Items.YELLOW_DYE),
                    prov.has(Items.YELLOW_DYE)
                )
                .unlockedBy(
                    "has_" + prov.safeName(Items.ANVIL),
                    prov.has(Items.ANVIL)
                )
                .unlockedBy(
                    "has_" + prov.safeName(Items.WHITE_DYE),
                    prov.has(Items.WHITE_DYE)
                )
                .save(prov);
        })
        .build()
        .register();

    // Functional Blocks

    public static final BlockEntry<Block> ROYAL_STEEL_CASING = NekoPlus.REGISTRUM
        .block("royal_steel_casing", Block::new)
        .initialProperties(() -> Blocks.NETHERITE_BLOCK)
        .properties(p -> p.strength(2f, 6.0F))
        .item()
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.MISC, ctx.get(), 4)
                .pattern(" A ")
                .pattern("A A")
                .pattern(" A ")
                .define('A', ModItems.ROYAL_STEEL_INGOT)
                .unlockedBy(
                    "has_" + prov.safeName(ModItems.ROYAL_STEEL_INGOT),
                    prov.has(ModItems.ROYAL_STEEL_INGOT)
                )
                .save(prov);
        })
        .build()
        .register();

//    public static final BlockEntry<SubGridCoreBlock> SUB_GRID_CORE = NekoPlus.REGISTRUM
//        .block("sub_grid_core", SubGridCoreBlock::new)
//        .initialProperties(() -> Blocks.IRON_BLOCK)
//        .defaultBlockstate()
//        .item()
//        .build()
//        .register();

    public static final BlockEntry<BatteryBlock> BATTERY = NekoPlus.REGISTRUM
        .block("battery", BatteryBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(NPBlockStateDispatches::battery)
        .item()
        .model(DataGenUtil::blockItem)
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.MISC, ctx.get())
                .pattern("ABA")
                .pattern("DED")
                .pattern("ACA")
                .define('A', NPItems.TITANIUM_ALLOY_INGOT)
                .define('B', ModBlocks.CHARGER)
                .define('C', ModBlocks.DISCHARGER)
                .define('D', ModItems.SUPER_CAPACITOR_EMPTY)
                .define('E', ModBlocks.MENGER_SPONGE)
                .unlockedBy("has_" + NPItems.TITANIUM_ALLOY_INGOT.getRegisteredName(), prov.has(NPItems.TITANIUM_ALLOY_INGOT))
                .unlockedBy("has_" + ModBlocks.CHARGER.getRegisteredName(), prov.has(ModBlocks.CHARGER))
                .unlockedBy("has_" + ModBlocks.DISCHARGER.getRegisteredName(), prov.has(ModBlocks.DISCHARGER))
                .unlockedBy("has_" + ModItems.SUPER_CAPACITOR_EMPTY.getRegisteredName(), prov.has(ModItems.SUPER_CAPACITOR_EMPTY))
                .unlockedBy("has_" + ModBlocks.MENGER_SPONGE.getRegisteredName(), prov.has(ModBlocks.MENGER_SPONGE))
                .save(prov);
        })
        .build()
        .register();

    public static final BlockEntry<HugeBatteryBlock> HUGE_BATTERY = NekoPlus.REGISTRUM
        .block("huge_battery", HugeBatteryBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .loot(NPSimpleMultiPartBlock::loot)
        .blockstate(NPBlockStateDispatches::hugeBattery)
        .item(NPSimpleMultiPartBlockItem<Cube3x3PartHalf>::new)
        .model(DataGenUtil::oversizedItem)
        .build()
        .register();

    public static final BlockEntry<GenericNetworkingPoleBlock> GENERIC_NETWORKING_POLE = NekoPlus.REGISTRUM
        .block("generic_networking_pole", GenericNetworkingPoleBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.isValidSpawn(Blocks::never).noOcclusion())
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .loot(NPSimpleMultiPartBlock::loot)
        .blockstate(NPBlockStateDispatches::genericNetworkingPole)
        .item(NPSimpleMultiPartBlockItem<Vertical3PartHalf>::new)
        .model(DataGenUtil::onlyInfo)
        .build()
        .register();

    public static final BlockEntry<ParticleStabilizerBlock> PARTICLE_STABILIZER = NekoPlus.REGISTRUM
        .block("particle_stabilizer", ParticleStabilizerBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(NPBlockStateDispatches::particleStabilizer)
        .item()
        .properties(p -> p.rarity(Rarity.UNCOMMON))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.MISC, ctx.get())
                .pattern("ADA")
                .pattern("BCB")
                .pattern("AEA")
                .define('A', ModItemTags.GEMS_TOPAZ)
                .define('B', ModBlocks.EMBER_GLASS)
                .define('C', ROYAL_STEEL_CASING)
                .define('D', NPItems.CRYOCOOLER)
                .define('E', ModItems.CIRCUIT_BOARD)
                .unlockedBy("has_" + ModItemTags.GEMS_TOPAZ.location().getPath(), prov.has(ModItemTags.GEMS_TOPAZ))
                .unlockedBy("has_" + ModBlocks.EMBER_GLASS.getRegisteredName(), prov.has(ModBlocks.EMBER_GLASS))
                .unlockedBy("has_" + ROYAL_STEEL_CASING.getRegisteredName(), prov.has(ROYAL_STEEL_CASING))
                .unlockedBy("has_" + NPItems.CRYOCOOLER.getRegisteredName(), prov.has(NPItems.CRYOCOOLER))
                .unlockedBy("has_" + ModItems.CIRCUIT_BOARD.getRegisteredName(), prov.has(ModItems.CIRCUIT_BOARD))
                .save(prov);
        })
        .model(DataGenUtil::blockItem)
        .build()
        .register();

    public static final BlockEntry<HighEnergyLaserBlock> HIGH_ENERGY_LASER = NekoPlus.REGISTRUM
        .block("high_energy_laser", HighEnergyLaserBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
        .blockstate(NPBlockStateDispatches::highEnergyLaser)
        .item()
        .model(DataGenUtil::blockItem)
        .properties(p -> p.rarity(Rarity.RARE))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.REDSTONE, ctx.get())
                .pattern(" A ")
                .pattern("CBC")
                .pattern("DED")
                .define('A', ModItems.TIN_NUGGET)
                .define('B', NPItems.CARBON_DIOXIDE_LASER_TUBE)
                .define('C', NPItems.TITANIUM_ALLOY_INGOT)
                .define('D', ModItems.TRANSCENDIUM_INGOT)
                .define('E', NPItems.INTEGRATED_CHIP_CIRCUIT_BOARD)
                .unlockedBy(
                    "has_" + ModItems.TIN_NUGGET.getRegisteredName(),
                    prov.has(ModItems.TIN_NUGGET)
                )
                .unlockedBy(
                    "has_" + NPItems.CARBON_DIOXIDE_LASER_TUBE.getRegisteredName(),
                    prov.has(NPItems.CARBON_DIOXIDE_LASER_TUBE)
                )
                .unlockedBy(
                    "has_" + NPItems.TITANIUM_ALLOY_INGOT.getRegisteredName(),
                    prov.has(NPItems.TITANIUM_ALLOY_INGOT)
                )
                .unlockedBy(
                    "has_" + NPItems.INTEGRATED_CHIP_CIRCUIT_BOARD.getRegisteredName(),
                    prov.has(NPItems.INTEGRATED_CHIP_CIRCUIT_BOARD)
                )
                .save(prov);
        })
        .build()
        .register();

    public static final BlockEntry<AnimatedItemDisplayTableBlock> ANIMATED_ITEM_DISPLAY_TABLE = NekoPlus.REGISTRUM
        .block("animated_item_display_table", AnimatedItemDisplayTableBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(NPBlockStateDispatches::animatedItemDisplayTable)
        .item()
        .model(DataGenUtil::blockItem)
        .build()
        .register();

    public static final BlockEntry<ProgrammableLogicGateBlock> PROGRAMMABLE_LOGIC_GATE = NekoPlus.REGISTRUM
        .block("programmable_logic_gate", ProgrammableLogicGateBlock::new)
        .properties(properties -> properties.strength(3.0F, 3.5F).sound(SoundType.STONE).noOcclusion())
        .blockstate(NPBlockStateDispatches::programmableLogicGate)
        .item()
        .recipe((ctx, prov) ->
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.REDSTONE, ctx.get())
                .pattern(" A ")
                .pattern("BCB")
                .pattern("DDD")
                .define('A', Ingredient.of(Items.REDSTONE_TORCH))
                .define('B', ModBlocks.ADVANCED_COMPARATOR)
                .define('C', NPItems.ADVANCED_PROCESSOR)
                .define('D', Ingredient.of(Items.IRON_INGOT))
                .unlockedBy(
                    "has_" + BuiltInRegistries.ITEM.getKey(Items.REDSTONE_TORCH).getPath(),
                    prov.has(Items.REDSTONE_TORCH)
                )
                .unlockedBy(
                    "has_" + ModBlocks.ADVANCED_COMPARATOR.getRegisteredName(),
                    prov.has(ModBlocks.ADVANCED_COMPARATOR)
                )
                .unlockedBy(
                    "has_" + NPItems.ADVANCED_PROCESSOR.getRegisteredName(),
                    prov.has(NPItems.ADVANCED_PROCESSOR)
                )
                .unlockedBy(
                    "has_" + BuiltInRegistries.ITEM.getKey(Items.IRON_INGOT).getPath(),
                    prov.has(Items.IRON_INGOT)
                )
                .save(prov, prov.safeKey(ctx.getId()))
        )
        .model(DataGenUtil::onlyInfo)
        .build()
        .register();

    public static final BlockEntry<BlastCrystalBlock> BLAST_CRYSTAL = NekoPlus.REGISTRUM
        .block("blast_crystal", BlastCrystalBlock::new)
        .initialProperties(() -> Blocks.STONE)
        .properties(it -> it.noOcclusion().sound(SoundType.GLASS))
        .blockstate(DataGenUtil::onlyState)
        .item()
        .model(DataGenUtil::blockItem)
        .build()
        .register();

    public static final BlockEntry<BlastCrystalBlock> CRACKED_BLAST_CRYSTAL = NekoPlus.REGISTRUM
        .block("cracked_blast_crystal", it -> new BlastCrystalBlock(it, BlastCrystalBlock.CrackStage.CRACKED))
        .initialProperties(() -> Blocks.STONE)
        .properties(it -> it.noOcclusion().sound(SoundType.GLASS))
        .blockstate(DataGenUtil::onlyState)
        .item()
        .model(DataGenUtil::blockItem)
        .build()
        .register();

    public static final BlockEntry<BlastCrystalBlock> DAMAGED_BLAST_CRYSTAL = NekoPlus.REGISTRUM
        .block("damaged_blast_crystal", it -> new BlastCrystalBlock(it, BlastCrystalBlock.CrackStage.DAMAGED))
        .initialProperties(() -> Blocks.STONE)
        .properties(it -> it.noOcclusion().sound(SoundType.GLASS))
        .blockstate(DataGenUtil::onlyState)
        .item()
        .model(DataGenUtil::blockItem)
        .build()
        .register();

    // Titanium Alloy Blocks

    public static final BlockEntry<Block> TITANIUM_ALLOY_BLOCK = NekoPlus.REGISTRUM
        .block("titanium_alloy_block", Block::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .tag(Tags.Blocks.STORAGE_BLOCKS, NPTags.Blocks.STORAGE_BLOCKS_TITANIUM_ALLOY)
        .item()
        .tag(Tags.Items.STORAGE_BLOCKS, NPTags.Items.STORAGE_BLOCKS_TITANIUM_ALLOY)
        .build()
        .register();

    public static final BlockEntry<Block> CUT_TITANIUM_ALLOY_BLOCK = NekoPlus.REGISTRUM
        .block("cut_titanium_alloy_block", Block::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .item()
        .recipe((ctx, prov) -> {
            SingleItemRecipeBuilder.stonecutting(
                    Ingredient.of(NPBlocks.TITANIUM_ALLOY_BLOCK),
                    RecipeCategory.BUILDING_BLOCKS,
                    ctx.get(),
                    4
                )
                .unlockedBy("hasitem", AnvilCraftDatagen.has(prov.getItems(), NPBlocks.TITANIUM_ALLOY_BLOCK))
                .save(prov, recipeLocation("stonecutting/cut_titanium_alloy_block"));
        })
        .build()
        .register();

    public static final BlockEntry<SlabBlock> CUT_TITANIUM_ALLOY_SLAB = NekoPlus.REGISTRUM
        .block("cut_titanium_alloy_slab", SlabBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate(() -> DataGenUtil.slabBlock(
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block")),
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block")),
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block")),
            _ -> NekoPlus.location("block/cut_titanium_alloy_block")
        ))
        .tag(BlockTags.SLABS)
        .item()
        .tag(ItemTags.SLABS)
        .recipe((ctx, prov) -> {
            SingleItemRecipeBuilder.stonecutting(
                Ingredient.of(NPBlocks.TITANIUM_ALLOY_BLOCK),
                RecipeCategory.BUILDING_BLOCKS,
                ctx.get(),
                8
            ).unlockedBy(
                AnvilCraftDatagen.hasItem(NPBlocks.TITANIUM_ALLOY_BLOCK),
                AnvilCraftDatagen.has(prov.getItems(), NPBlocks.TITANIUM_ALLOY_BLOCK)
            ).save(
                prov,
                recipeLocation("stonecutting/cut_titanium_alloy_slab_from_titanium_alloy_block")
            );

            SingleItemRecipeBuilder.stonecutting(
                Ingredient.of(NPBlocks.CUT_TITANIUM_ALLOY_BLOCK),
                RecipeCategory.BUILDING_BLOCKS,
                ctx.get(),
                2
            ).unlockedBy(
                AnvilCraftDatagen.hasItem(NPBlocks.CUT_TITANIUM_ALLOY_BLOCK),
                AnvilCraftDatagen.has(prov.getItems(), NPBlocks.CUT_TITANIUM_ALLOY_BLOCK)
            ).save(
                prov,
                recipeLocation("stonecutting/cut_titanium_alloy_slab_from_cut_titanium_alloy_block")
            );
        })
        .build()
        .register();


    public static final BlockEntry<StairBlock> CUT_TITANIUM_ALLOY_STAIR = NekoPlus.REGISTRUM
        .block(
            "cut_titanium_alloy_stair",
            properties -> new StairBlock(NPBlocks.CUT_TITANIUM_ALLOY_BLOCK.getDefaultState(), properties)
        )
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate(() -> DataGenUtil.stairsBlock(
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block")),
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block")),
            _ -> new Material(NekoPlus.location("block/cut_titanium_alloy_block"))
        ))
        .tag(BlockTags.STAIRS)
        .item()
        .tag(ItemTags.STAIRS)
        .recipe((ctx, prov) -> {
            SingleItemRecipeBuilder.stonecutting(
                    Ingredient.of(NPBlocks.TITANIUM_ALLOY_BLOCK),
                    RecipeCategory.BUILDING_BLOCKS,
                    ctx.get(),
                    4
                ).unlockedBy(
                    AnvilCraftDatagen.hasItem(NPBlocks.TITANIUM_ALLOY_BLOCK),
                    AnvilCraftDatagen.has(prov.getItems(), NPBlocks.TITANIUM_ALLOY_BLOCK)
                )
                .save(
                    prov,
                    recipeLocation("stonecutting/cut_royal_steel_slab_from_royal_steel_block")
                );

            SingleItemRecipeBuilder.stonecutting(
                    Ingredient.of(NPBlocks.CUT_TITANIUM_ALLOY_BLOCK),
                    RecipeCategory.BUILDING_BLOCKS,
                    ctx.get(),
                    1
                ).unlockedBy(
                    AnvilCraftDatagen.hasItem(NPBlocks.CUT_TITANIUM_ALLOY_BLOCK),
                    AnvilCraftDatagen.has(prov.getItems(), NPBlocks.CUT_TITANIUM_ALLOY_BLOCK)
                )
                .save(
                    prov,
                    recipeLocation("stonecutting/cut_royal_steel_slab_from_cut_royal_steel_block")
                );
        })
        .build()
        .register();

    public static final BlockEntry<FatAnvilBlock> TITANIUM_ALLOY_ANVIL = NekoPlus.REGISTRUM
        .block("titanium_alloy_anvil", FatAnvilBlock::new)
        .initialProperties(() -> Blocks.ANVIL)
        .properties(p -> p.pushReaction(PushReaction.NORMAL))
        .tag(
            ModBlockTags.ANVIL_TIER_0,
            ModBlockTags.ANVIL_TIER_1,
            BlockTags.ANVIL,
            ModBlockTags.CANT_BROKEN_ANVIL,
            BlockTags.MINEABLE_WITH_PICKAXE
        )
        .properties(p -> p.isValidSpawn(Blocks::never).strength(5.0f, 1200f))
        .blockstate(NPBlockStateDispatches::titaniumAlloyAnvil)
        .item()
        .tag(ItemTags.ANVIL)
        .recipe((src, ctx) -> {
            ShapedRecipeBuilder.shaped(ctx.getItems(), RecipeCategory.TOOLS, src.get())
                .pattern("AAA")
                .pattern(" B ")
                .pattern("BBB")
                .define('A', TITANIUM_ALLOY_BLOCK)
                .define('B', NPItems.TITANIUM_ALLOY_INGOT)
                .unlockedBy(
                    "has_" + ctx.safeName(TITANIUM_ALLOY_BLOCK),
                    ctx.has(TITANIUM_ALLOY_BLOCK)
                )
                .unlockedBy(
                    "has_" + ctx.safeName(NPItems.TITANIUM_ALLOY_INGOT),
                    ctx.has(NPItems.TITANIUM_ALLOY_INGOT)
                )
                .save(ctx);
        })
        .build()
        .register();

    // Ores And Metal Blocks

    public static final BlockEntry<Block> NETHERITE_SCRAP_BLOCK = NekoPlus.REGISTRUM
        .block("netherite_scrap_block", Block::new)
        .initialProperties(() -> Blocks.RAW_IRON_BLOCK)
        .defaultBlockstate()
        .item()
        .recipe((ctx, prov) -> {
            prov.storage(() -> Items.NETHERITE_SCRAP, RecipeCategory.MISC, ctx);
        })
        .build()
        .register();

    public static final BlockEntry<Block> DEEPSLATE_NICKEL_ORE = NekoPlus.REGISTRUM
        .block("deepslate_nickel_ore", Block::new)
        .initialProperties(() -> Blocks.DEEPSLATE_IRON_ORE)
        .loot((tables, block) -> tables.add(block, tables.createOreDrop(block, NPItems.RAW_NICKEL.get())))
        .tag(Tags.Blocks.ORES, Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, NPTags.Blocks.ORES_NICKEL)
        .item()
        .tag(Tags.Items.ORES, Tags.Items.ORES_IN_GROUND_DEEPSLATE, NPTags.Items.ORES_NICKEL)
        .build()
        .register();

    public static final BlockEntry<Block> RAW_NICKEL_BLOCK = NekoPlus.REGISTRUM
        .block("raw_nickel_block", Block::new)
        .initialProperties(() -> Blocks.RAW_IRON_BLOCK)
        .tag(Tags.Blocks.STORAGE_BLOCKS, NPTags.Blocks.STORAGE_BLOCKS_RAW_NICKEL)
        .item()
        .tag(Tags.Items.STORAGE_BLOCKS, NPTags.Items.STORAGE_BLOCKS_RAW_NICKEL)
        .build()
        .register();

    public static final BlockEntry<Block> NICKEL_BLOCK = NekoPlus.REGISTRUM
        .block("nickel_block", Block::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .tag(Tags.Blocks.STORAGE_BLOCKS, NPTags.Blocks.STORAGE_BLOCKS_NICKEL)
        .recipe((ctx, prov) ->
            SuperHeatingRecipe.builder()
                .requires(prov.getItems(), NPTags.Items.STORAGE_BLOCKS_RAW_NICKEL)
                .result(ctx.get(), 2)
                .save(prov, NekoPlus.location("super_heating/metal_block/nickel_block_from_raw_nickel_block"))
        )
        .item()
        .tag(Tags.Items.STORAGE_BLOCKS, NPTags.Items.STORAGE_BLOCKS_NICKEL)
        .build()
        .register();

    public static final BlockEntry<NickelPressurePlateBlock> NICKEL_PRESSURE_PLATE = NekoPlus.REGISTRUM
        .block("nickel_pressure_plate", NickelPressurePlateBlock::new)
        .initialProperties(NPBlocks.NICKEL_BLOCK::get)
        .properties(p -> p.forceSolidOn()
            .instrument(NoteBlockInstrument.BASS)
            .noCollision()
            .strength(0.5F)
            .pushReaction(PushReaction.DESTROY)
            .sound(SoundType.METAL))
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.PRESSURE_PLATES)
        .blockstate(() -> DataGenUtil.pressurePlateBlock(NekoPlus.location("block/nickel_block")))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.REDSTONE, ctx.get())
                .pattern("AA")
                .define('A', NPTags.Items.INGOTS_NICKEL)
                .unlockedBy("has_nickel_ingot", prov.has(NPTags.Items.INGOTS_NICKEL))
                .save(prov, prov.safeKey(NekoPlus.location("nickel_pressure_plate_from_ingots_nickel")));
            StampingRecipe.builder()
                .requires(prov.getItems(), NPTags.Items.INGOTS_NICKEL)
                .result(ctx.get())
                .save(prov, NekoPlus.location("stamping/nickel_pressure_plate"));
        })
        .item()
        .model(DataGenUtil::blockItem)
        .tag(ModItemTags.PLATES, ModItemTags.bindC("plates/nickel"))
        .build()
        .register();

    public static final BlockEntry<ColoredFallingBlock> BASALT_SAND = NekoPlus.REGISTRUM
        .block("basalt_sand", properties -> new ColoredFallingBlock(new ColorRGBA(0x3B3B3B), properties))
        .initialProperties(() -> Blocks.SAND)
        .tag(BlockTags.MINEABLE_WITH_SHOVEL)
        .recipe((ctx, prov) ->
            BlockCrushRecipe.builder()
                .input(Blocks.BASALT)
                .result(ctx.get())
                .save(prov, NekoPlus.location("block_crush/basalt_sand"))
        )
        .simpleItem()
        .register();

    public static final BlockEntry<Block> FOUNDRY_SAND = NekoPlus.REGISTRUM
        .block("foundry_sand", Block::new)
        .initialProperties(() -> Blocks.SAND)
        .tag(BlockTags.MINEABLE_WITH_SHOVEL)
        .recipe((ctx, prov) ->
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.BUILDING_BLOCKS, ctx.get())
                .pattern("QO")
                .pattern("OQ")
                .define('Q', ModBlocks.QUARTZ_SAND.get())
                .define('O', NPItems.OLIVINE.get())
                .unlockedBy("has_" + prov.safeName(NPItems.OLIVINE.get()), prov.has(NPItems.OLIVINE.get()))
                .unlockedBy("has_" + prov.safeName(ModBlocks.QUARTZ_SAND.get()), prov.has(ModBlocks.QUARTZ_SAND.get()))
                .save(prov, prov.safeKey(NekoPlus.location("foundry_sand")))
        )
        .simpleItem()
        .register();

    // End of Game Blocks

    public static final BlockEntry<StellarEngineBlock> STELLAR_ENGINE = NekoPlus.REGISTRUM
        .block("stellar_engine", StellarEngineBlock::new)
        .initialProperties(() -> Blocks.NETHERITE_BLOCK)
        .properties(p -> p.sound(SoundType.METAL)
            .noOcclusion()
            .emissiveRendering((_, _, _) -> true)
        )
        .blockstate(DataGenUtil::onlyState)
        .item()
        .properties(p -> p.rarity(Rarity.EPIC))
        .model(DataGenUtil::onlyInfo)
        .build()
        .register();

    public static final BlockEntry<TardisBlock> TARDIS = NekoPlus.REGISTRUM
        .block("tardis", TardisBlock::new)
        .initialProperties(() -> Blocks.NETHERITE_BLOCK)
        .properties(p -> p.sound(SoundType.METAL)
            .noOcclusion()
            .explosionResistance(114514)
        )
        .blockstate(DataGenUtil::onlyState)
        .loot((tab, block) -> tab.add(
            block,
            LootTable.lootTable()
                .withPool(
                    tab.applyExplosionCondition(
                        block,
                        LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(
                                LootItem.lootTableItem(block)
                                    .when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(
                                                TardisBlock.PART,
                                                Part3.BOTTOM
                                            ))
                                    )
                            )
                    )
                )
        ))
        .item()
        .properties(p -> p.rarity(Rarity.EPIC))
        .model(DataGenUtil::onlyInfo)
        .build()
        .register();

    /*
    public static final BlockEntry<MineralFountainPressurizerBlock> MINERAL_FOUNTAIN_PRESSURIZER = NekoPlus.REGISTRUM
        .block("mineral_fountail_pressurizer", MineralFountainPressurizerBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .loot((tab, block) -> tab.add(
            block,
            LootTable.lootTable()
                .withPool(
                    tab.applyExplosionCondition(
                        block,
                        LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(
                                LootItem.lootTableItem(block)
                                    .when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(
                                                MineralFountainPressurizerBlock.PART,
                                                Cube323PartHalf.BOTTOM_CENTER
                                            ))
                                    )
                            )
                    )
                )
        ))
        .item()
        .build()
        .register();
    */

    // Decoration Blocks

    public static final BlockEntry<InstructBlock> UPSIDEDOWN_QUESTION_MARK = NekoPlus.REGISTRUM
        .block("upsidedown_question_mark", InstructBlock::new)
        .initialProperties(() -> Blocks.STONE)
        .properties(p -> p.noOcclusion().noCollision().lightLevel(_ -> 10))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .simpleItem()
        .register();

    public static final BlockEntry<InstructBlock> UPSIDEDOWN_EXCLAMATION_MARK = NekoPlus.REGISTRUM
        .block("upsidedown_exclamation_mark", InstructBlock::new)
        .initialProperties(() -> Blocks.STONE)
        .properties(p -> p.noOcclusion().noCollision().lightLevel(_ -> 10))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .simpleItem()
        .register();

    public static ResourceKey<Recipe<?>> recipeLocation(String path) {
        return ResourceKey.create(Registries.RECIPE, NekoPlus.location(path));
    }


    public static void setupRegistration() {
    }
}
