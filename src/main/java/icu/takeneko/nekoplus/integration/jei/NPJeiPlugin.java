package icu.takeneko.nekoplus.integration.jei;

import dev.anvilcraft.lib.v2.recipe.InWorldRecipe;
import dev.anvilcraft.lib.v2.recipe.init.recipe.LibRecipeTypes;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.integration.jei.AnvilCraftJeiPlugin;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.ItemInjectRecipe;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPItems;
import icu.takeneko.nekoplus.all.NPRecipeTypes;
import icu.takeneko.nekoplus.integration.jei.categories.AirCondensingRecipeCategory;
import icu.takeneko.nekoplus.integration.jei.categories.LaserEtchingRecipeCategory;
import icu.takeneko.nekoplus.recipe.AirCondensingRecipe;
import lombok.extern.slf4j.Slf4j;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
@Slf4j
public class NPJeiPlugin implements IModPlugin {
    public static final RecipeType<RecipeHolder<AirCondensingRecipe>> AIR_CONDENSING_TYPE = createRecipeHolderType("air_condensing");
    public static final RecipeType<RecipeHolder<InWorldRecipe>> LASER_ETCHING_TYPE = createRecipeHolderType("laser_etching");

    @Override
    public ResourceLocation getPluginUid() {
        return NekoPlus.location("jei");
    }

    public static <R extends Recipe<?>> RecipeType<RecipeHolder<R>> createRecipeHolderType(String name) {
        return RecipeType.createRecipeHolderType(NekoPlus.location(name));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return;
        }
        RecipeManager recipeManager = connection.getRecipeManager();
        List<RecipeHolder<AirCondensingRecipe>> airCondensing = new ArrayList<>(
            recipeManager.getAllRecipesFor(NPRecipeTypes.AIR_CONDENSING)
        );
        List<RecipeHolder<InWorldRecipe>> laserEtching = recipeManager
            .getAllRecipesFor(LibRecipeTypes.IN_WORLD_RECIPE.get())
            .stream()
            .filter(holder -> NekoPlus.MODID.equals(holder.id().getNamespace())
                && holder.id().getPath().startsWith("laser_etching/"))
            .toList();

        log.info("Loading {} recipes for {}", airCondensing.size(), NPRecipeTypes.AIR_CONDENSING);
        log.info("Loading {} laser etching recipes", laserEtching.size());

        registration.addRecipes(AIR_CONDENSING_TYPE, airCondensing);
        registration.addRecipes(LASER_ETCHING_TYPE, laserEtching);
        registration.addRecipes(
            AnvilCraftJeiPlugin.ITEM_INJECT,
            List.of(new RecipeHolder<>(
                NekoPlus.location("item_inject/generic_networking_pole"),
                ItemInjectRecipe.builder()
                    .inputBlock(ModBlocks.TRANSMISSION_POLE)
                    .requires(NPItems.ADVANCED_PROCESSOR)
                    .resultBlock(NPBlocks.GENERIC_NETWORKING_POLE)
                    .buildRecipe()
            ))
        );
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
            new AirCondensingRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
            new LaserEtchingRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(
            AIR_CONDENSING_TYPE,
            NPItems.AIR_FILTER,
            NPBlocks.PARTICLE_STABILIZER
        );
        registration.addRecipeCatalysts(
            LASER_ETCHING_TYPE,
            NPBlocks.HIGH_ENERGY_LASER,
            ModBlocks.RUBY_LASER
        );
    }
}
