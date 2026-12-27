package icu.takeneko.nekoplus.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import icu.takeneko.nekoplus.all.NPDataComponents;
import icu.takeneko.nekoplus.all.NPRecipeTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public final class ModularEnhancementSmithingRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<ModularEnhancementSmithingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
            Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
            Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition)
        ).apply(instance, ModularEnhancementSmithingRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ModularEnhancementSmithingRecipe> STREAM_CODEC = StreamCodec.composite(
        CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
        ModularEnhancementSmithingRecipe::new
    );

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public ModularEnhancementSmithingRecipe(CommonInfo commonInfo, Ingredient template, Ingredient base, Ingredient addition) {
        super(commonInfo);
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(template);
    }

    @Override
    public Ingredient baseIngredient() {
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(template, base, addition));
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return super.matches(input, level) && !input.base().has(NPDataComponents.ENHANCEMENT_MODULE);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack result = input.base().copyWithCount(1);
        result.set(NPDataComponents.ENHANCEMENT_MODULE, List.of());
        return result;
    }

    @Override
    public RecipeSerializer<ModularEnhancementSmithingRecipe> getSerializer() {
        return NPRecipeTypes.MODULAR_ENHANCEMENT_SERIALIZER;
    }
}
