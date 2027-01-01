package icu.takeneko.nekoplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import icu.takeneko.nekoplus.all.NPDataComponents;
import icu.takeneko.nekoplus.all.NPRecipeTypes;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.stream.Stream;

@Getter
public final class ModularEnhancementSmithingRecipe implements SmithingRecipe {
    public static final MapCodec<ModularEnhancementSmithingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Ingredient.CODEC.fieldOf("template").forGetter(ModularEnhancementSmithingRecipe::getTemplate),
            Ingredient.CODEC.fieldOf("base").forGetter(ModularEnhancementSmithingRecipe::getBase),
            Ingredient.CODEC.fieldOf("addition").forGetter(ModularEnhancementSmithingRecipe::getAddition)
        ).apply(instance, ModularEnhancementSmithingRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ModularEnhancementSmithingRecipe> STREAM_CODEC =
        StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC,
            ModularEnhancementSmithingRecipe::getTemplate,
            Ingredient.CONTENTS_STREAM_CODEC,
            ModularEnhancementSmithingRecipe::getBase,
            Ingredient.CONTENTS_STREAM_CODEC,
            ModularEnhancementSmithingRecipe::getAddition,
            ModularEnhancementSmithingRecipe::new
        );

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public ModularEnhancementSmithingRecipe(Ingredient template, Ingredient base, Ingredient addition) {
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return this.template.test(input.template())
            && this.base.test(input.base())
            && this.addition.test(input.addition())
            && !input.base().has(NPDataComponents.ENHANCEMENT_MODULE);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.base().copyWithCount(1);
        result.set(NPDataComponents.ENHANCEMENT_MODULE, List.of());
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return this.template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return this.base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return this.addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return Stream.of(this.template, this.base, this.addition).anyMatch(Ingredient::hasNoItems);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NPRecipeTypes.MODULAR_ENHANCEMENT_SERIALIZER;
    }
}
