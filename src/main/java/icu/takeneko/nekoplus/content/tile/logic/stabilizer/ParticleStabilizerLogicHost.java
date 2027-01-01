package icu.takeneko.nekoplus.content.tile.logic.stabilizer;

import icu.takeneko.nekoplus.foundation.inventory.NPItemHandlerSlice;
import icu.takeneko.nekoplus.recipe.AirCondensingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public interface ParticleStabilizerLogicHost {

    ItemStack getTriggerItem();

    ItemStack getSecondInputItem();

    int getSecondInputCount();

    ItemStack tryConsumeSecondInput(int amount);

    ItemStack tryConsumeTriggerItem();

    NPItemHandlerSlice getOutputItemHandler();

    BlockPos getBlockPos();

    boolean hasValidWorkingState();

    void resetCooldown();

    void setCooldown(int cooldown);

    void resetState();

    @Nullable
    Level getLevel();

    void setProgress(int progress);

    void setMaxProgress(int value);

    int getProgress();

    @Nullable
    AirCondensingRecipe getCurrentRecipe();

    void setCurrentRecipe(@Nullable AirCondensingRecipe recipe);
}
