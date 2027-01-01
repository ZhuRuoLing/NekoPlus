package icu.takeneko.nekoplus.recipe;

import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPDataComponents;
import icu.takeneko.nekoplus.foundation.item.module.NPEnhancementModule;
import icu.takeneko.nekoplus.foundation.item.module.type.NPEnhancementModuleType;
import icu.takeneko.nekoplus.item.EnhancementModuleItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

public class ModuleAssembleRecipe extends CustomRecipe {
    public static final ResourceLocation NAME = NekoPlus.location("crafting_module_assemble");

    public static final RecipeSerializer<ModuleAssembleRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(
        ModuleAssembleRecipe::new
    );

    public ModuleAssembleRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isEnhanceableEquipment(ItemStack itemStack) {
        return itemStack.is(Tags.Items.TOOLS) || itemStack.is(Tags.Items.ARMORS) || itemStack.is(Items.ELYTRA);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int equipmentCount = 0;
        List<ItemStack> modules = new ArrayList<>();
        ItemStack equipment = null;
        for (ItemStack item : input.items()) {
            if (item.isEmpty()) continue;
            if (item.getItem() instanceof EnhancementModuleItem<?>) {
                modules.add(item);
            } else if (isEnhanceableEquipment(item)) {
                equipmentCount++;
                equipment = item;
            } else {
                return false;
            }
        }
        if (equipmentCount != 1 || equipment == null || modules.isEmpty()) return false;
        List<NPEnhancementModule> installedModules = equipment.get(NPDataComponents.ENHANCEMENT_MODULE);
        if (installedModules == null) return false;

        List<NPEnhancementModuleType<?>> moduleTypes = new ArrayList<>(installedModules.size() + modules.size());
        for (NPEnhancementModule installedModule : installedModules) {
            moduleTypes.add(installedModule.getType());
        }

        for (ItemStack module : modules) {
            if (!(module.getItem() instanceof EnhancementModuleItem<?> moduleItem)) {
                return false;
            }
            NPEnhancementModuleType<?> moduleType = moduleItem.getModuleType();
            if (!moduleType.appliesTo(equipment)) {
                return false;
            }
            long count = moduleTypes.stream()
                .filter(it -> it == moduleType)
                .count();
            if ((count + 1) > moduleType.installationLimit()) {
                return false;
            }
            moduleTypes.add(moduleType);
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        int equipmentCount = 0;
        List<ItemStack> modules = new ArrayList<>();
        ItemStack equipment = null;
        for (ItemStack item : input.items()) {
            if (item.isEmpty()) continue;
            if (item.getItem() instanceof EnhancementModuleItem<?>) {
                modules.add(item);
            } else if (isEnhanceableEquipment(item)) {
                equipmentCount++;
                equipment = item.copyWithCount(1);
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (equipmentCount != 1 || equipment == null || modules.isEmpty()) {
            return ItemStack.EMPTY;
        }
        List<NPEnhancementModule> existingModules = equipment.get(NPDataComponents.ENHANCEMENT_MODULE);
        if (existingModules == null) {
            return ItemStack.EMPTY;
        }
        List<NPEnhancementModule> moduleList = new ArrayList<>(existingModules);
        List<NPEnhancementModuleType<?>> moduleTypes = new ArrayList<>(existingModules.size() + modules.size());
        for (NPEnhancementModule existingModule : existingModules) {
            moduleTypes.add(existingModule.getType());
        }
        List<NPEnhancementModuleType<?>> addedTypes = new ArrayList<>(modules.size());
        for (ItemStack module : modules) {
            if (!(module.getItem() instanceof EnhancementModuleItem<?> moduleItem)) {
                return ItemStack.EMPTY;
            }
            NPEnhancementModuleType<?> moduleType = moduleItem.getModuleType();
            long count = moduleTypes.stream()
                .filter(it -> it == moduleType)
                .count();
            if (!moduleType.appliesTo(equipment) || (count + 1) > moduleType.installationLimit()) {
                return ItemStack.EMPTY;
            }
            moduleTypes.add(moduleType);
            addedTypes.add(moduleType);
            moduleList.add(moduleType.factory().create());
        }
        equipment.set(NPDataComponents.ENHANCEMENT_MODULE, moduleList);
        for (NPEnhancementModuleType<?> addedType : addedTypes) {
            addedType.postAssemble(equipment);
        }
        return equipment;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
