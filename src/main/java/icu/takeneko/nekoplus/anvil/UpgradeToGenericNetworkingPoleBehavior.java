package icu.takeneko.nekoplus.anvil;

import dev.dubhe.anvilcraft.api.anvil.IAnvilBehavior;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import dev.dubhe.anvilcraft.block.TransmissionPoleBlock;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.util.AabbUtil;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPItems;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class UpgradeToGenericNetworkingPoleBehavior implements IAnvilBehavior {
    private static final int REPLACE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    public static boolean matches(BlockState state) {
        return isPolePart(state, Vertical3PartHalf.TOP);
    }

    private static boolean isPolePart(BlockState state, Vertical3PartHalf part) {
        return state.is(ModBlocks.TRANSMISSION_POLE) && state.getValue(TransmissionPoleBlock.HALF) == part;
    }

    @Override
    public boolean handle(
        Level level,
        BlockPos hitBlockPos,
        BlockState hitBlockState,
        float fallDistance,
        AnvilEvent.OnLand event
    ) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        BlockState top = serverLevel.getBlockState(hitBlockPos);
        if (!matches(hitBlockState) || !matches(top)) return false;
        BlockPos basePos = ModBlocks.TRANSMISSION_POLE.get().getMainPartPos(hitBlockPos, top);
        BlockPos midPos = basePos.above();
        BlockState base = serverLevel.getBlockState(basePos);
        BlockState mid = serverLevel.getBlockState(midPos);
        if (!isPolePart(base, Vertical3PartHalf.BOTTOM) || !isPolePart(mid, Vertical3PartHalf.MID)) return false;

        for (ItemEntity entity : serverLevel.getEntitiesOfClass(
            ItemEntity.class,
            AabbUtil.createInclusive(hitBlockPos, hitBlockPos.above())
        )) {
            ItemStack stack = entity.getItem();
            if (!entity.isAlive() || stack.isEmpty() || !stack.is(NPItems.ADVANCED_PROCESSOR)) continue;

            if (!placePole(serverLevel, basePos, midPos, hitBlockPos)) {
                serverLevel.setBlock(basePos, base, REPLACE_FLAGS);
                serverLevel.setBlock(midPos, mid, REPLACE_FLAGS);
                serverLevel.setBlock(hitBlockPos, top, REPLACE_FLAGS);
                return false;
            }
            if (stack.getCount() == 1) {
                entity.discard();
            } else {
                entity.setItem(stack.copyWithCount(stack.getCount() - 1));
            }
            return true;
        }
        return false;
    }

    private static boolean placePole(ServerLevel level, BlockPos basePos, BlockPos midPos, BlockPos topPos) {
        BlockState air = Blocks.AIR.defaultBlockState();
        GenericNetworkingPoleBlock pole = NPBlocks.GENERIC_NETWORKING_POLE.get();
        BlockState base = pole.defaultBlockState().setValue(GenericNetworkingPoleBlock.HALF, Vertical3PartHalf.BOTTOM);
        if (!level.setBlock(topPos, air, REPLACE_FLAGS)
            || !level.setBlock(midPos, air, REPLACE_FLAGS)
            || !level.setBlock(basePos, base, REPLACE_FLAGS)) {
            return false;
        }

        pole.setPlacedBy(level, basePos, base, null, ItemStack.EMPTY);
        return level.getBlockState(basePos) == base
            && level.getBlockState(midPos) == pole.placedState(Vertical3PartHalf.MID, base)
            && level.getBlockState(topPos) == pole.placedState(Vertical3PartHalf.TOP, base);
    }
}
