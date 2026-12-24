package icu.takeneko.nekoplus.block;

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import dev.dubhe.anvilcraft.block.power.transmitting.TransmissionPoleBlock;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import icu.takeneko.nekoplus.all.NPBlockEntities;
import icu.takeneko.nekoplus.foundation.block.NPSimpleMultiPartBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class GenericNetworkingPoleBlock extends NPSimpleMultiPartBlock<Vertical3PartHalf> implements EntityBlock {
    public static final EnumProperty<Vertical3PartHalf> HALF = TransmissionPoleBlock.HALF;
    public static final BooleanProperty OVERLOAD = TransmissionPoleBlock.OVERLOAD;

    public GenericNetworkingPoleBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any()
            .setValue(HALF, Vertical3PartHalf.BOTTOM)
            .setValue(OVERLOAD, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, OVERLOAD);
    }

    @Override
    public EnumProperty<Vertical3PartHalf> getPart() {
        return HALF;
    }

    @Override
    public Vertical3PartHalf[] getParts() {
        return Vertical3PartHalf.values();
    }

    @Override
    public VoxelShape getPartShape(BlockState state) {
        return switch (state.getValue(HALF)) {
            case BOTTOM -> TransmissionPoleBlock.TRANSMISSION_POLE_BASE;
            case MID -> TransmissionPoleBlock.TRANSMISSION_POLE_MID;
            case TOP -> TransmissionPoleBlock.TRANSMISSION_POLE_TOP;
        };
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isMainPart(state) ? NPBlockEntities.GENERIC_NETWORKING_POLE.get().create(pos, state) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
            BlockUIMenuType.openUI(serverPlayer, getMainPartPos(pos, state));
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.SUCCESS;
    }
}
