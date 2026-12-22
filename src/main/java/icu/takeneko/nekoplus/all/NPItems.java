package icu.takeneko.nekoplus.all;

import dev.anvilcraft.lib.v2.recipe.builder.InWorldRecipeBuilder;
import dev.anvilcraft.lib.v2.registrum.util.DataIngredient;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.RecipeUnlockedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import dev.anvilcraft.lib.v2.registrum.util.entry.ItemEntry;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.init.recipe.ModRecipeTriggers;
import dev.dubhe.anvilcraft.recipe.ChargerChargingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.FastCookingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.StampingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.SuperHeatingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.TimeWarpRecipe;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.foundation.item.module.impl.AntiGravityModule;
import icu.takeneko.nekoplus.foundation.item.module.impl.ExoskeletalLegFrameModule;
import icu.takeneko.nekoplus.foundation.item.module.impl.HologramProjectorModule;
import icu.takeneko.nekoplus.foundation.item.module.impl.MechanicalHeartModule;
import icu.takeneko.nekoplus.foundation.item.module.impl.PortableBatteryModule;
import icu.takeneko.nekoplus.foundation.item.module.impl.TitaniumCrystalModule;
import icu.takeneko.nekoplus.item.EnhancementModuleItem;
import icu.takeneko.nekoplus.item.ModularSmithingTemplateItem;
import icu.takeneko.nekoplus.recipe.AirCondensingRecipe;
import icu.takeneko.nekoplus.internal.StampingPlatformsInternals;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public class NPItems {
    static {
        NekoPlus.REGISTRUM.defaultCreativeTab(NPCreativeTabs.TAB.key());
    }

    // Metals And Ores

    public static final ItemEntry<Item> TITANIUM_ALLOY_INGOT = NekoPlus.REGISTRUM
        .item("titanium_alloy_ingot", Item::new)
        .recipe((c, p) -> {
            SuperHeatingRecipe.builder()
                .requires(p.getItems(), ModItemTags.TITANIUM_INGOTS)
                .requires(Items.IRON_INGOT)
                .result(c.get(), 2)
                .save(p, p.safeId(NekoPlus.location(c.getName() + "_superheating")));
            p.storage(c, RecipeCategory.MISC, NPBlocks.TITANIUM_ALLOY_BLOCK);
        })
        .register();

    public static final ItemEntry<Item> TITANIUM_ALLOY_NUGGET = NekoPlus.REGISTRUM
        .item("titanium_alloy_nugget", Item::new)
        .recipe((c, p) ->
            p.storage(c, RecipeCategory.MISC, TITANIUM_ALLOY_INGOT)
        )
        .register();

    public static final ItemEntry<Item> RAW_NICKEL = NekoPlus.REGISTRUM
        .item("raw_nickel", Item::new)
        .tag(Tags.Items.RAW_MATERIALS, NPTags.Items.RAW_MATERIALS_NICKEL)
        .recipe((c, p) -> {
            p.storage(c, RecipeCategory.BUILDING_BLOCKS, NPBlocks.RAW_NICKEL_BLOCK);
            TimeWarpRecipe.builder()
                .requires(p.getItems(), NPTags.Items.STORAGE_BLOCKS_NICKEL)
                .result(c.get(), 3)
                .save(p, NekoPlus.location("time_warp/raw_nickel"));
        })
        .register();

    public static final ItemEntry<Item> NICKEL_INGOT = NekoPlus.REGISTRUM
        .item("nickel_ingot", Item::new)
        .tag(Tags.Items.INGOTS, NPTags.Items.INGOTS_NICKEL)
        .recipe((c, p) -> {
            p.storage(c, RecipeCategory.BUILDING_BLOCKS, NPBlocks.NICKEL_BLOCK);
            p.smeltingAndBlasting(
                DataIngredient.items(RAW_NICKEL.get()), RecipeCategory.MISC,
                CookingBookCategory.MISC, c, 0.7F
            );
            p.smeltingAndBlasting(
                DataIngredient.items(NPBlocks.DEEPSLATE_NICKEL_ORE.get()), RecipeCategory.MISC,
                CookingBookCategory.MISC, c, 0.7F
            );
            SuperHeatingRecipe.builder()
                .requires(p.getItems(), NPTags.Items.RAW_MATERIALS_NICKEL, 8)
                .requires(ModItems.EARTH_CORE_SHARD)
                .result(c.get(), 24)
                .save(p, NekoPlus.location("super_heating/raw/nickel_ingot"));
        })
        .register();

    public static final ItemEntry<Item> NICKEL_NUGGET = NekoPlus.REGISTRUM
        .item("nickel_nugget", Item::new)
        .tag(Tags.Items.NUGGETS, NPTags.Items.NUGGETS_NICKEL)
        .recipe((c, p) ->
            p.storage(c, RecipeCategory.MISC, NICKEL_INGOT)
        )
        .register();

    public static final ItemEntry<Item> OLIVINE = NekoPlus.REGISTRUM
        .item("olivine", Item::new)
        .tag(Tags.Items.GEMS, NPTags.Items.GEMS_OLIVINE)
        .register();

    // Crafting Materials

    public static final ItemEntry<Item> ADVANCED_PROCESSOR = NekoPlus.REGISTRUM
        .item("advanced_processor", Item::new)
        .recipe((ctx, prov) -> {
            Identifier recipeId = ctx.getId().withPrefix("laser_etching/");
            ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, recipeId);
            var recipe = InWorldRecipeBuilder.compatible(ModRecipeTriggers.ON_ANVIL_FALL_ON.get())
                .icon(new ItemStackTemplate(ctx.get()))
                .hasItemIngredient(input -> input.of(ModItems.PROCESSOR).count(1).offset(0, -0.125, 0).range(0.75, 0.25, 0.75))
                .hasBlock(block -> block.of(ModBlocks.STAMPING_PLATFORM.get()).below(1).with(StampingPlatformsInternals.LASER_TARGETED, true))
                .spawnItem(0, -1, 0, new ItemStackTemplate(ctx.get()))
                .build();
            Advancement.Builder advancement = prov.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(prov.resolve(recipeKey)))
                .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                .requirements(AdvancementRequirements.Strategy.OR);
            prov.accept(recipeKey, recipe, advancement.build(ctx.getId().withPrefix("recipes/laser_etching/")));
        })
        .register();

    public static final ItemEntry<Item> INTEGRATED_CHIP_CIRCUIT_BOARD = NekoPlus.REGISTRUM
        .item("integrated_chip_circuit_board", Item::new)
        .recipe((c, p) -> {
            ShapedRecipeBuilder.shaped(p.getItems(), RecipeCategory.MISC, c.get())
                .pattern("ABB")
                .pattern("ACB")
                .pattern("DDD")
                .define('A', NPTags.Items.SILVER_PLATE)
                .define('B', ModItems.CIRCUIT_BOARD)
                .define('C', ADVANCED_PROCESSOR)
                .define('D', ModItems.HARDENED_RESIN)
                .unlockedBy("has_silver_plate", p.has(NPTags.Items.SILVER_PLATE))
                .unlockedBy(
                    "has_" + p.safeName(ModItems.CIRCUIT_BOARD),
                    p.has(ModItems.CIRCUIT_BOARD)
                )
                .unlockedBy(
                    "has_" + ADVANCED_PROCESSOR.getRegisteredName(),
                    p.has(ADVANCED_PROCESSOR)
                )
                .unlockedBy(
                    "has_" + ModItems.HARDENED_RESIN.getRegisteredName(),
                    p.has(ModItems.HARDENED_RESIN)
                )
                .save(p);
        })
        .register();

    // Modular Enhancement Materials

    public static final ItemEntry<ModularSmithingTemplateItem> MODULAR_ENHANCEMENT_TEMPLATE = NekoPlus.REGISTRUM
        .item("modular_enhancement_template", ModularSmithingTemplateItem::new)
        .tag(ModItemTags.TEMPLATES)
        .register();

    public static final ItemEntry<Item> ENHANCEMENT_MODULE_BASE = NekoPlus.REGISTRUM
        .item("enhancement_module_base", Item::new)
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.TOOLS, ctx.get(), 16)
                .pattern("DC ")
                .pattern("BAB")
                .define('A', INTEGRATED_CHIP_CIRCUIT_BOARD)
                .define('B', Items.COPPER_INGOT)
                .define('C', ModBlocks.POWER_CONVERTER_SMALL)
                .define('D', ModItems.CAPACITOR_EMPTY)
                .unlockedBy(
                    "has_" + INTEGRATED_CHIP_CIRCUIT_BOARD.getRegisteredName(),
                    prov.has(INTEGRATED_CHIP_CIRCUIT_BOARD)
                )
                .unlockedBy(
                    "has_" + prov.safeName(Items.COPPER_INGOT),
                    prov.has(Items.COPPER_INGOT)
                )
                .unlockedBy(
                    "has_" + ModBlocks.POWER_CONVERTER_SMALL.getRegisteredName(),
                    prov.has(ModBlocks.POWER_CONVERTER_SMALL)
                )
                .unlockedBy(
                    "has_" + ModItems.CAPACITOR_EMPTY.getRegisteredName(),
                    prov.has(ModItems.CAPACITOR_EMPTY)
                ).save(prov);
        })
        .register();

    // Modular Enhancement Modules

    public static final ItemEntry<EnhancementModuleItem<AntiGravityModule>> ANTI_GRAVITY_MODULE = NekoPlus.REGISTRUM
        .item("anti_gravity_module", p -> new EnhancementModuleItem<>(p, AntiGravityModule.TYPE))
        .register();

    public static final ItemEntry<EnhancementModuleItem<TitaniumCrystalModule>> TITANIUM_CRYSTAL_MODULE = NekoPlus.REGISTRUM
        .item("titanium_crystal_module", p -> new EnhancementModuleItem<>(p, TitaniumCrystalModule.TYPE))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.TOOLS, ctx.get(), 1)
                .pattern("BBB")
                .pattern("B B")
                .pattern("BAB")
                .define('A', ENHANCEMENT_MODULE_BASE)
                .define('B', NPBlocks.TITANIUM_ALLOY_BLOCK)
                .unlockedBy(
                    "has_" + ENHANCEMENT_MODULE_BASE.getRegisteredName(),
                    prov.has(ENHANCEMENT_MODULE_BASE)
                )
                .unlockedBy(
                    "has_" + NPBlocks.TITANIUM_ALLOY_BLOCK.getRegisteredName(),
                    prov.has(NPBlocks.TITANIUM_ALLOY_BLOCK)
                ).save(prov);
        })
        .register();

    public static final DeferredItem<EnhancementModuleItem<HologramProjectorModule>> HOLOGRAM_PROJECTOR_MODULE =
        DeferredItem.createItem(NekoPlus.location("hologram_projector_module"));
    /*
    public static final ItemEntry<EnhancementModuleItem<HologramProjectorModule>> HOLOGRAM_PROJECTOR_MODULE = NekoPlus.REGISTRUM
        .item("hologram_projector_module", p -> new EnhancementModuleItem<>(p, HologramProjectorModule.TYPE))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.TOOLS, ctx.get(), 1)
                .pattern("BCD")
                .pattern("B E")
                .pattern("BAF")
                .define('A', ENHANCEMENT_MODULE_BASE)
                .define('B', Items.GLASS)
                .define('C', NPItems.ADVANCED_PROCESSOR)
                .define('D', ModBlocks.RUBY_PRISM)
                .define('E', ModBlocks.RUBY_LASER)
                .define('F', ModBlocks.INDUCTION_LIGHT)
                .unlockedBy(
                    "has_" + ENHANCEMENT_MODULE_BASE.getRegisteredName(),
                    prov.has(ENHANCEMENT_MODULE_BASE)
                )
                .unlockedBy(
                    "has_" + prov.safeId(Items.GLASS).getPath(),
                    prov.has(Items.GLASS)
                )
                .unlockedBy(
                    "has_" + NPItems.ADVANCED_PROCESSOR.getRegisteredName(),
                    prov.has(NPItems.ADVANCED_PROCESSOR)
                )
                .unlockedBy(
                    "has_" + ModBlocks.RUBY_PRISM.getRegisteredName(),
                    prov.has(ModBlocks.RUBY_PRISM)
                )
                .unlockedBy(
                    "has_" + ModBlocks.RUBY_LASER.getRegisteredName(),
                    prov.has(ModBlocks.RUBY_LASER)
                )
                .unlockedBy(
                    "has_" + ModBlocks.INDUCTION_LIGHT.getRegisteredName(),
                    prov.has(ModBlocks.INDUCTION_LIGHT)
                )
                .save(prov);
        })
        .register();
    */

    public static final ItemEntry<EnhancementModuleItem<MechanicalHeartModule>> MECHANICAL_HEART_MODULE = NekoPlus.REGISTRUM
        .item("mechanical_heart_module", p -> new EnhancementModuleItem<>(p, MechanicalHeartModule.TYPE))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.TOOLS, ctx.get(), 1)
                .pattern("BCB")
                .pattern("DED")
                .pattern("BAB")
                .define('A', ENHANCEMENT_MODULE_BASE)
                .define('B', ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
                .define('C', ModBlocks.MAGNETIC_CHUTE)
                .define('D', ModItems.CAPACITOR)
                .define('E', ModBlocks.FLUID_TANK)
                .unlockedBy(
                    "has_" + ENHANCEMENT_MODULE_BASE.getRegisteredName(),
                    prov.has(ENHANCEMENT_MODULE_BASE)
                )
                .unlockedBy(
                    "has_" + ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK.getRegisteredName(),
                    prov.has(ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
                )
                .unlockedBy(
                    "has_" + ModBlocks.MAGNETIC_CHUTE.getRegisteredName(),
                    prov.has(ModBlocks.MAGNETIC_CHUTE)
                )
                .unlockedBy(
                    "has_" + ModItems.CAPACITOR.getRegisteredName(),
                    prov.has(ModItems.CAPACITOR)
                )
                .unlockedBy(
                    "has_" + ModBlocks.FLUID_TANK.getRegisteredName(),
                    prov.has(ModBlocks.FLUID_TANK)
                )
                .save(prov);
        })
        .register();

    public static final ItemEntry<EnhancementModuleItem<ExoskeletalLegFrameModule>> EXOSKELETAL_LEG_FRAME_MODULE = NekoPlus.REGISTRUM
        .item("exoskeletal_leg_frame_module", p -> new EnhancementModuleItem<>(p, ExoskeletalLegFrameModule.TYPE))
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.TOOLS, ctx.get(), 1)
                .pattern("DCD")
                .pattern("EBE")
                .pattern("FAF")
                .define('A', ENHANCEMENT_MODULE_BASE)
                .define('B', NPItems.STABILIZE_POWDER)
                .define('C', NPBlocks.ROYAL_STEEL_CASING)
                .define('D', Items.STICKY_PISTON)
                .define('E', Items.BLUE_ICE)
                .define('F', ModBlocks.CUT_HEAVY_IRON_SLAB)
                .unlockedBy(
                    "has_" + ENHANCEMENT_MODULE_BASE.getRegisteredName(),
                    prov.has(ENHANCEMENT_MODULE_BASE)
                )
                .unlockedBy(
                    "has_" + NPItems.STABILIZE_POWDER.getRegisteredName(),
                    prov.has(NPItems.STABILIZE_POWDER)
                )
                .unlockedBy(
                    "has_" + NPBlocks.ROYAL_STEEL_CASING.getRegisteredName(),
                    prov.has(NPBlocks.ROYAL_STEEL_CASING)
                )
                .unlockedBy(
                    "has_" + prov.safeId(Items.STICKY_PISTON).getPath(),
                    prov.has(Items.STICKY_PISTON)
                )
                .unlockedBy(
                    "has_" + prov.safeId(Items.BLUE_ICE).getPath(),
                    prov.has(Items.BLUE_ICE)
                )
                .unlockedBy(
                    "has_" + ModBlocks.CUT_HEAVY_IRON_SLAB.getRegisteredName(),
                    prov.has(ModBlocks.CUT_HEAVY_IRON_SLAB)
                )
                .save(prov);
        })
        .register();

    public static final DeferredItem<EnhancementModuleItem<PortableBatteryModule>> PORTABLE_BATTERY_MODULE =
        DeferredItem.createItem(NekoPlus.location("portable_battery_module"));
    /*
    public static final ItemEntry<EnhancementModuleItem<PortableBatteryModule>> PORTABLE_BATTERY_MODULE = NekoPlus.REGISTRUM
        .item("portable_battery_module", p -> new EnhancementModuleItem<>(p, PortableBatteryModule.TYPE))
        .register();
    */

    public static final ItemEntry<Item> DRY_ICE = NekoPlus.REGISTRUM
        .item("dry_ice", Item::new)
        .tag(NPTags.Items.DRY_ICES)
        .register();

    public static final ItemEntry<Item> SULFUR = NekoPlus.REGISTRUM
        .item("sulfur", Item::new)
        .tag(Tags.Items.DUSTS, NPTags.Items.SULFUR_DUSTS, NPTags.Items.SULFUR)
        .recipe((ctx, prov) -> {
            AirCondensingRecipe.builder()
                .dimension(prov.resolve(BuiltinDimensionTypes.NETHER))
                .results(List.of(new ItemStackTemplate(ctx.get(), 8), new ItemStackTemplate(DRY_ICE.asItem(), 1)))
                .probability(new ConstantValue(0.3f))
                .ticks(10)
                .build()
                .save(prov, NekoPlus.location("air_condensing/nether"));
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.BUILDING_BLOCKS, Items.SULFUR)
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', NPTags.Items.SULFUR_DUSTS)
                .unlockedBy("has_sulfur_dust", prov.has(NPTags.Items.SULFUR_DUSTS))
                .save(prov, ResourceKey.create(Registries.RECIPE, NekoPlus.location("sulfur_block")));
            ShapelessRecipeBuilder.shapeless(prov.getItems(), RecipeCategory.MISC, ctx.get(), 9)
                .requires(NPTags.Items.STORAGE_BLOCKS_SULFUR)
                .unlockedBy("has_sulfur_block", prov.has(NPTags.Items.STORAGE_BLOCKS_SULFUR))
                .save(prov, ResourceKey.create(Registries.RECIPE, NekoPlus.location("sulfur_from_sulfur_block")));
        })
        .register();

    // More Crafting Materials

    public static final ItemEntry<Item> CHARGED_LEVITATION_POWDER = NekoPlus.REGISTRUM
        .item("charged_levitation_powder", Item::new)
        .recipe((c, p) -> {
            ChargerChargingRecipe.builder(p.getItems())
                .requires(ModItems.LEVITATION_POWDER)
                .result(c.get())
                .power(-8)
                .time(20)
                .save(p, p.safeId(NekoPlus.location(c.getName() + "_charging")));
        })
        .register();

    public static final ItemEntry<Item> STABILIZE_POWDER = NekoPlus.REGISTRUM
        .item("stabilize_powder", Item::new)
        .tag(Tags.Items.DUSTS)
        .recipe((c, p) -> {
            SuperHeatingRecipe.builder()
                .requires(p.getItems(), NPTags.Items.SULFUR_DUSTS, 8)
                .requires(Items.LAPIS_LAZULI, 2)
                .requires(Items.REDSTONE, 3)
                .requires(NPItems.CHARGED_LEVITATION_POWDER, 5)
                .result(c.get(), 18)
                .save(p, p.safeId(NekoPlus.location(c.getName() + "_superheating")));
        })
        .register();

    public static final ItemEntry<Item> CARBON_DIOXIDE_LASER_TUBE = NekoPlus.REGISTRUM
        .item("carbon_dioxide_laser_tube", Item::new)
        .recipe((ctx, prov) -> {
            ShapedRecipeBuilder.shaped(prov.getItems(), RecipeCategory.MISC, ctx.get())
                .pattern(" A ")
                .pattern("CBC")
                .define('A', DRY_ICE)
                .define('B', Items.GLASS_BOTTLE)
                .define('C', ModItems.SILVER_NUGGET)
                .unlockedBy("has_" + DRY_ICE.getRegisteredName(), prov.has(DRY_ICE))
                .unlockedBy("has_" + prov.safeName(Items.GLASS_BOTTLE), prov.has(Items.GLASS_BOTTLE))
                .unlockedBy(
                    "has_" + ModItems.SILVER_NUGGET.getRegisteredName(),
                    prov.has(ModItems.SILVER_NUGGET)
                )
                .save(prov);
        })
        .register();

    public static final ItemEntry<Item> NANOFILTRATION_MEMBRANE = NekoPlus.REGISTRUM
        .item("nanofiltration_membrane", Item::new)
        .recipe((c, p) -> {
            StampingRecipe.builder()
                .requires(ModItems.HARDENED_RESIN, 4)
                .result(c.get())
                .save(p, p.safeId(NekoPlus.location(c.getName() + "_stamping")));
        })
        .register();

    public static final ItemEntry<Item> AIR_FILTER = NekoPlus.REGISTRUM
        .item("air_filter", Item::new)
        .model(DataGenUtil::onlyInfo)
        .recipe((c, p) -> {
            ShapedRecipeBuilder.shaped(p.getItems(), RecipeCategory.MISC, c.get())
                .pattern(" A ")
                .pattern("ABA")
                .pattern(" A ")
                .define('A', NPItems.TITANIUM_ALLOY_NUGGET)
                .define('B', NANOFILTRATION_MEMBRANE)
                .unlockedBy(
                    "has_" + p.safeName(NANOFILTRATION_MEMBRANE),
                    p.has(NANOFILTRATION_MEMBRANE)
                )
                .unlockedBy(
                    "has_" + p.safeName(TITANIUM_ALLOY_NUGGET),
                    p.has(TITANIUM_ALLOY_NUGGET)
                )
                .save(p);
        })
        .register();

    public static final ItemEntry<Item> CRYOCOOLER = NekoPlus.REGISTRUM
        .item("cryocooler", Item::new)
        .model(DataGenUtil::onlyInfo)
        .recipe((c, p) -> ShapedRecipeBuilder.shaped(p.getItems(), RecipeCategory.MISC, c.get())
            .pattern("CDC")
            .pattern("ABA")
            .pattern(" C ")
            .define('A', Tags.BlockItems.STORAGE_BLOCKS_COPPER.item())
            .define('B', Blocks.BLUE_ICE)
            .define('C', ModItemTags.GEMS_SAPPHIRE)
            .define('D', ModItems.CIRCUIT_BOARD)
            .unlockedBy("has_gem_sapphire", p.has(ModItemTags.GEMS_SAPPHIRE))
            .save(p))
        .register();

    // Foods

    public static final ItemEntry<Item> DIRT_BALL = NekoPlus.REGISTRUM
        .item("dirt_ball", Item::new)
        .tag(NPTags.Items.CHROME_BALLS)
        .properties(p -> p.food(
            new FoodProperties.Builder()
                .alwaysEdible()
                .nutrition(5)
                .saturationModifier(5)
                .build()
        ))
        .recipe((ctx, prov) -> {
            FastCookingRecipe.builder()
                .requires(Items.DIRT, 16)
                .requires(Items.DYE.red(), 1)
                .requires(Items.DYE.orange(), 1)
                .requires(Items.DYE.green(), 1)
                .requires(Items.DYE.blue(), 1)
                .result(ctx.get(), 16)
                .save(prov, NekoPlus.location(ctx.getName()));
        })
        .register();

    public static final ItemEntry<Item> GUMMY_BEAR = NekoPlus.REGISTRUM
        .item("gummy_bear", Item::new)
        .properties(p -> p.food(
            new FoodProperties.Builder()
                .alwaysEdible()
                .nutrition(2)
                .saturationModifier(2)
                .build()
        ))
        .model(DataGenUtil::onlyInfo)
        .recipe((ctx, prov) -> {
            FastCookingRecipe.builder()
                .requires(ModItems.RESIN, 2)
                .requires(Items.SUGAR, 2)
                .requires(Items.DYE.orange(), 1)
                .result(ctx.get(), 5)
                .save(prov, NekoPlus.location(ctx.getName()));
        })
        .register();

    public static void setupRegistration() {
    }
}
