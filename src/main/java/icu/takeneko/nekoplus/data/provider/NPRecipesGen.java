package icu.takeneko.nekoplus.data.provider;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lib.v2.util.predicate.ChanceBlockState;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.BlockCompressRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.MeshRecipe;
import dev.dubhe.anvilcraft.recipe.mineral.AroundRequirement;
import dev.dubhe.anvilcraft.recipe.mineral.MineralFountainActiveRecipe;
import dev.dubhe.anvilcraft.recipe.multiblock.MultiblockConversionRecipe;
import dev.dubhe.anvilcraft.recipe.multiblock.MultiblockRecipe;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPItems;
import icu.takeneko.nekoplus.all.NPTags;
import icu.takeneko.nekoplus.block.HugeBatteryBlock;
import icu.takeneko.nekoplus.recipe.AirCondensingRecipe;
import icu.takeneko.nekoplus.recipe.ModularEnhancementSmithingRecipe;
import icu.takeneko.nekoplus.recipe.ModuleAssembleRecipe;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;

import java.util.List;

public class NPRecipesGen {
    public static void addRecipes(RegistrumRecipeProvider provider) {
        MineralFountainActiveRecipe.builder()
            .fromBlock(BlockStatePredicate.builder().of(Blocks.NETHERRACK).build())
            .require(new AroundRequirement(BlockStatePredicate.builder().of(NPBlocks.NETHERITE_SCRAP_BLOCK.get()).build(), 4))
            .toBlock(new ChanceBlockState(Blocks.ANCIENT_DEBRIS.defaultBlockState(), 1.0F))
            .save(provider, NekoPlus.location("mineral_fountain/ancient_debris"));

        AirCondensingRecipe.builder()
            .dimension(provider.resolve(BuiltinDimensionTypes.END))
            .results(List.of(new ItemStack(ModItems.LEVITATION_POWDER.asItem(), 4)))
            .probability(ConstantValue.exactly(0.8f))
            .ticks(10)
            .build()
            .save(provider, NekoPlus.location("air_condensing/end"));

        BlockCompressRecipe.builder()
            .input(ModBlocks.GUNPOWDER_BLOCK.get())
            .input(ModBlocks.PIEZOELECTRIC_CRYSTAL.get())
            .result(NPBlocks.BLAST_CRYSTAL.get())
            .save(provider, NekoPlus.location("block_smear/blast_crystal"));

        SpecialRecipeBuilder.special(category -> new ModularEnhancementSmithingRecipe(
            Ingredient.of(NPItems.MODULAR_ENHANCEMENT_TEMPLATE.get()),
            CompoundIngredient.of(
                Ingredient.of(Tags.Items.TOOLS),
                Ingredient.of(Tags.Items.ARMORS),
                Ingredient.of(Items.ELYTRA)
            ),
            Ingredient.of(NPItems.ADVANCED_PROCESSOR.get())
        )).save(provider, NekoPlus.location("smithing/modular_enhancement"));

        SpecialRecipeBuilder.special(ModuleAssembleRecipe::new)
            .save(provider, NekoPlus.location("crafting/module_assemble"));

        addBasaltRecipes(provider);
        addMultiBlockRecipes(provider);
    }

    private static void addBasaltRecipes(RegistrumRecipeProvider provider) {
        MeshRecipe.builder()
            .requires(NPBlocks.BASALT_SAND)
            .result(NPBlocks.BASALT_SAND, 0.5F)
            .result(Items.IRON_NUGGET, 0.25F)
            .result(NPItems.OLIVINE, 0.15F)
            .result(NPItems.NICKEL_NUGGET, 0.20F)
            .save(provider, NekoPlus.location("mesh/basalt_sand"));

        MineralFountainActiveRecipe.builder()
            .require(
                new AroundRequirement(
                    BlockStatePredicate.builder()
                        .of(NPTags.Blocks.STORAGE_BLOCKS_RAW_NICKEL)
                        .build(),
                    4
                )
            )
            .fromBlock(BlockStatePredicate.builder().of(Blocks.DEEPSLATE).build())
            .toBlock(new ChanceBlockState(NPBlocks.DEEPSLATE_NICKEL_ORE.get().defaultBlockState(), 1.0F))
            .save(provider, NekoPlus.location("mineral_fountain/deepslate_nickel_ore"));
    }

    public static void addMultiBlockRecipes(RegistrumRecipeProvider provider) {
        MultiblockRecipe.builder(NPBlocks.HUGE_BATTERY)
            .layer("AAA", "A A", "AAA")
            .layer("A A", " B ", "A A")
            .layer("AAA", "A A", "AAA")
            .symbol('A', ModBlocks.MENGER_SPONGE)
            .symbol('B', NPBlocks.BATTERY)
            .save(provider, NekoPlus.location("multiblock/huge_battery_item"));

        MultiblockConversionRecipe.builder()
            .inputLayer("AAA", "A A", "AAA")
            .inputLayer("A A", " B ", "A A")
            .inputLayer("AAA", "A A", "AAA")
            .inputSymbol('A', ModBlocks.MENGER_SPONGE)
            .inputSymbol('B', NPBlocks.BATTERY)
            .outputLayer("ABC", "DEF", "GHI")
            .outputLayer("JKL", "MNO", "PQR")
            .outputLayer("STU", "VWX", "YZ[")
            .outputSymbol('A', hugeBatteryState(Cube3x3PartHalf.BOTTOM_WN))
            .outputSymbol('B', hugeBatteryState(Cube3x3PartHalf.BOTTOM_N))
            .outputSymbol('C', hugeBatteryState(Cube3x3PartHalf.BOTTOM_EN))
            .outputSymbol('D', hugeBatteryState(Cube3x3PartHalf.BOTTOM_W))
            .outputSymbol('E', hugeBatteryState(Cube3x3PartHalf.BOTTOM_CENTER))
            .outputSymbol('F', hugeBatteryState(Cube3x3PartHalf.BOTTOM_E))
            .outputSymbol('G', hugeBatteryState(Cube3x3PartHalf.BOTTOM_WS))
            .outputSymbol('H', hugeBatteryState(Cube3x3PartHalf.BOTTOM_S))
            .outputSymbol('I', hugeBatteryState(Cube3x3PartHalf.BOTTOM_ES))
            .outputSymbol('J', hugeBatteryState(Cube3x3PartHalf.MID_WN))
            .outputSymbol('K', hugeBatteryState(Cube3x3PartHalf.MID_N))
            .outputSymbol('L', hugeBatteryState(Cube3x3PartHalf.MID_EN))
            .outputSymbol('M', hugeBatteryState(Cube3x3PartHalf.MID_W))
            .outputSymbol('N', hugeBatteryState(Cube3x3PartHalf.MID_CENTER))
            .outputSymbol('O', hugeBatteryState(Cube3x3PartHalf.MID_E))
            .outputSymbol('P', hugeBatteryState(Cube3x3PartHalf.MID_WS))
            .outputSymbol('Q', hugeBatteryState(Cube3x3PartHalf.MID_S))
            .outputSymbol('R', hugeBatteryState(Cube3x3PartHalf.MID_ES))
            .outputSymbol('S', hugeBatteryState(Cube3x3PartHalf.TOP_WN))
            .outputSymbol('T', hugeBatteryState(Cube3x3PartHalf.TOP_N))
            .outputSymbol('U', hugeBatteryState(Cube3x3PartHalf.TOP_EN))
            .outputSymbol('V', hugeBatteryState(Cube3x3PartHalf.TOP_W))
            .outputSymbol('W', hugeBatteryState(Cube3x3PartHalf.TOP_CENTER))
            .outputSymbol('X', hugeBatteryState(Cube3x3PartHalf.TOP_E))
            .outputSymbol('Y', hugeBatteryState(Cube3x3PartHalf.TOP_WS))
            .outputSymbol('Z', hugeBatteryState(Cube3x3PartHalf.TOP_S))
            .outputSymbol('[', hugeBatteryState(Cube3x3PartHalf.TOP_ES))
            .save(provider, NekoPlus.location("multiblock/huge_battery_blocks"));
    }

    private static BlockStatePredicate.Builder hugeBatteryState(Cube3x3PartHalf part) {
        return BlockStatePredicate.builder()
            .of(NPBlocks.HUGE_BATTERY)
            .with(HugeBatteryBlock.PART, part)
            .with(HugeBatteryBlock.DISCHARGING, false)
            .with(HugeBatteryBlock.OVERLOAD, true);
    }
}
