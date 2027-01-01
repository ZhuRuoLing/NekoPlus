package icu.takeneko.nekoplus.block.tile;

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib2.syncdata.field.ManagedFieldHolder;
import dev.dubhe.anvilcraft.api.item.IDiskCloneable;
import icu.takeneko.nekoplus.block.ProgrammableLogicGateBlock;
import icu.takeneko.nekoplus.content.tile.logic.fpg.PinMode;
import icu.takeneko.nekoplus.content.tile.logic.fpg.PinState;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.ExpEvaluationContext;
import icu.takeneko.nekoplus.foundation.block.tile.NPSynedBlockEntity;
import icu.takeneko.nekoplus.foundation.block.tile.NPUIBlock;
import icu.takeneko.nekoplus.foundation.ui.NPUI;
import icu.takeneko.nekoplus.ui.ProgrammableLogicGateUI;
import icu.takeneko.nekoplus.util.thirdparty.appeng.api.orientation.RelativeSide;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ProgrammableLogicGateBlockEntity
    extends NPSynedBlockEntity
    implements NPUIBlock.Provider, IDiskCloneable, PinState.Callback {

    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(ProgrammableLogicGateBlockEntity.class);

    @Persisted
    @DescSynced
    @Getter
    private final PinState pinR = new PinState("r", PinMode.INPUT, RelativeSide.LEFT, this);

    @Persisted
    @DescSynced
    @Getter
    private final PinState pinG = new PinState("g", PinMode.INPUT, RelativeSide.BACK, this);

    @Persisted
    @DescSynced
    @Getter
    private final PinState pinB = new PinState("b", PinMode.INPUT, RelativeSide.RIGHT, this);

    @Persisted
    @DescSynced
    @Getter
    private final PinState pinW = new PinState("w", PinMode.OUTPUT, RelativeSide.FRONT, this);

    private final PinState[] pins = new PinState[]{
        pinR, pinG, pinB, pinW
    };

    public ProgrammableLogicGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        pinR.bind(ProgrammableLogicGateBlock.RED_ENABLE);
        pinG.bind(ProgrammableLogicGateBlock.GREEN_ENABLE);
        pinB.bind(ProgrammableLogicGateBlock.BLUE_ENABLE);
        pinW.bind(ProgrammableLogicGateBlock.WHITE_ENABLE);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public ModularUI getModularUI(BlockUIMenuType.BlockUIHolder holder) {
        return NPUI.of(new ProgrammableLogicGateUI(this), holder);
    }

    public void updatePins() {
        if (level == null) return;
        BlockPos blockPos = getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        ExpEvaluationContext context = new ExpEvaluationContext();
        pinR.updateContext(context);
        pinG.updateContext(context);
        pinB.updateContext(context);
        pinW.updateContext(context);
        blockState = pinR.update(level, blockPos, blockState, context);
        blockState = pinG.update(level, blockPos, blockState, context);
        blockState = pinB.update(level, blockPos, blockState, context);
        blockState = pinW.update(level, blockPos, blockState, context);
        level.setBlockAndUpdate(blockPos, blockState);
    }

    @Override
    public void scheduleUpdate() {
        if (level instanceof ServerLevel) {
            level.scheduleTick(getBlockPos(), getBlockState().getBlock(), 1);
        }
    }

    public int getSignal(Direction face) {
        for (PinState pin : pins) {
            if (pin.getDirection(this.getBlockState()) == face && pin.getMode() == PinMode.OUTPUT) {
                return pin.getState() ? 15 : 0;
            }
        }
        return 0;
    }

    @Override
    public void storeDiskData(CompoundTag tag) {
        tag.put("r", pinR.serializeToTag());
        tag.put("g", pinG.serializeToTag());
        tag.put("b", pinB.serializeToTag());
        tag.put("w", pinW.serializeToTag());
    }

    @Override
    public void applyDiskData(CompoundTag tag) {
        if (tag.contains("r")) pinR.deserializeFromTag(tag.getCompound("r"));
        if (tag.contains("g")) pinG.deserializeFromTag(tag.getCompound("g"));
        if (tag.contains("b")) pinB.deserializeFromTag(tag.getCompound("b"));
        if (tag.contains("w")) pinW.deserializeFromTag(tag.getCompound("w"));
        scheduleUpdate();
    }
}
