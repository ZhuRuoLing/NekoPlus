package icu.takeneko.nekoplus.integration.jei.categories;

import dev.anvilcraft.lib.v2.recipe.InWorldRecipe;
import dev.anvilcraft.lib.v2.recipe.outcome.SpawnItem;
import dev.anvilcraft.lib.v2.recipe.predicate.item.HasItemIngredient;
import dev.dubhe.anvilcraft.block.RubyLaserBlock;
import dev.dubhe.anvilcraft.client.support.RenderSupport;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.integration.jei.util.JeiRenderHelper;
import dev.dubhe.anvilcraft.integration.jei.util.JeiSlotUtil;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.block.HighEnergyLaserBlock;
import icu.takeneko.nekoplus.integration.jei.NPJeiPlugin;
import mezz.jei.api.gui.ITickTimer;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class LaserEtchingRecipeCategory extends NPBaseRecipeCategory<RecipeHolder<InWorldRecipe>> {
    public static final Component TITLE = Component.translatable("category.nekoplus.laser_etching");

    private final ITickTimer timerLaserIterate;

    public LaserEtchingRecipeCategory(IGuiHelper helper) {
        super(
            helper,
            TITLE,
            NPJeiPlugin.LASER_ETCHING_TYPE,
            helper.createDrawableItemStack(NPBlocks.HIGH_ENERGY_LASER.asStack()),
            162,
            80
        );
        this.timerLaserIterate = helper.createTickTimer(40, 80, true);
    }

    @Override
    public void draw(
        RecipeHolder<InWorldRecipe> recipe,
        IRecipeSlotsView recipeSlotsView,
        GuiGraphics guiGraphics,
        double mouseX,
        double mouseY
    ) {
        float anvilYOffset = JeiRenderHelper.getAnvilAnimationOffset(timer);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(1, 1, 1);
        guiGraphics.pose().scale(0.7943f, 0.7943f, 0.8f);
        guiGraphics.drawString(
            Minecraft.getInstance().font,
            Component.translatable("category.nekoplus.laser_etching.laser_requirement"),
            0,
            0,
            0xFFFFFFFF
        );
        guiGraphics.pose().popPose();

        BlockState blockState;
        if (timerLaserIterate.getValue() >= 40) {
            blockState = ModBlocks.RUBY_LASER.getDefaultState().setValue(RubyLaserBlock.FACING, Direction.UP);
        } else {
            blockState = NPBlocks.HIGH_ENERGY_LASER.getDefaultState().setValue(
                HighEnergyLaserBlock.FACING,
                Direction.UP
            );
        }

        RenderSupport.renderBlock(
            guiGraphics,
            blockState,
            81,
            57,
            0,
            12,
            RenderSupport.SINGLE_BLOCK
        );

        RenderSupport.renderBlock(
            guiGraphics,
            ModBlocks.STAMPING_PLATFORM.getDefaultState(),
            81,
            40,
            0,
            12,
            RenderSupport.SINGLE_BLOCK
        );

        RenderSupport.renderBlock(
            guiGraphics,
            Blocks.ANVIL.defaultBlockState(),
            81,
            20 + anvilYOffset,
            0,
            12,
            RenderSupport.SINGLE_BLOCK
        );

        arrowIn.draw(guiGraphics, 54, 30);
        arrowOutputFromBelow.draw(guiGraphics, 92, 29);
        JeiSlotUtil.drawDefaultInputSlots(guiGraphics, slotDefault, 1);
        JeiSlotUtil.drawDefaultOutputSlots(guiGraphics, slotDefault, 1);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<InWorldRecipe> recipe, IFocusGroup focuses) {
        recipe.value().conflicting().stream()
            .filter(HasItemIngredient.class::isInstance)
            .map(HasItemIngredient.class::cast)
            .findFirst()
            .ifPresent(input -> {
                IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, 21, 24);
                for (ItemStack item : input.getItem().getItems()) {
                    slot.addItemStack(item);
                }
            });
        recipe.value().outcomes().stream()
            .filter(SpawnItem.class::isInstance)
            .map(SpawnItem.class::cast)
            .findFirst()
            .ifPresent(output -> builder.addSlot(RecipeIngredientRole.OUTPUT, 125, 24).addItemStack(output.item()));
    }
}
