package icu.takeneko.nekoplus.block.tile;

import dev.dubhe.anvilcraft.api.laser.LaserComponentMap;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import dev.dubhe.anvilcraft.block.entity.BaseLaserBlockEntity;
import icu.takeneko.nekoplus.all.NPLaserComponents;
import icu.takeneko.nekoplus.block.HighEnergyLaserBlock;
import icu.takeneko.nekoplus.content.tile.laser.PureHighEnergyLaserComponent;
import icu.takeneko.nekoplus.foundation.Tickable;
import icu.takeneko.nekoplus.foundation.block.tile.NPPowerConsumer;
import icu.takeneko.nekoplus.internal.LaserRendererInternals;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class HighEnergyLaserBlockEntity extends BaseLaserBlockEntity implements NPPowerConsumer, Tickable {
    public static final int HIGH_ENERGY_LASER_COLOR = 0xff8000ff;

    @Nullable
    @Getter
    @Setter
    private PowerGrid grid;

    public HighEnergyLaserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void configureLaserComponents(LaserComponentMap components) {
        super.configureLaserComponents(components);
        components.put(NPLaserComponents.PURE_HIGH_ENERGY, PureHighEnergyLaserComponent.PURE);
    }

    @Override
    public void tick() {
        if (level != null) {
            tick(level);
        }
    }

    @Override
    public void tick(Level level) {
        this.resetState();
        flushState();
        if (isSwitchedOn()) {
            emitLaser(getFacing());
        } else {
            if (irradiateBlockPos != null && level.getBlockEntity(irradiateBlockPos) instanceof BaseLaserBlockEntity irradiateBlockEntity) {
                irradiateBlockEntity.onCancelingIrradiation(this);
            }
            ((LaserRendererInternals.Extension) this).onTurnOff();
            updateIrradiateBlockPos(null);
        }
        super.tick(level);
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return level;
    }

    @Override
    public BlockPos getPos() {
        return getBlockPos();
    }

    @Override
    protected int getBaseLaserLevel() {
        return isSwitchedOn() ? 64 : 0;
    }

    @Override
    public Direction getFacing() {
        return getBlockState().getValue(HighEnergyLaserBlock.FACING);
    }

    @Override
    public int getInputPower() {
        return getPoweredState() ? 0 : 1024;
    }

    @Override
    public void setOverload(boolean value) {
        if (level != null) {
            level.setBlockAndUpdate(getBlockPos(), getBlockState().setValue(HighEnergyLaserBlock.OVERLOAD, value));
        }
    }

    @Override
    public boolean isOverload() {
        return getBlockState().getValue(HighEnergyLaserBlock.OVERLOAD);
    }

    @Override
    public void onIrradiated(BaseLaserBlockEntity baseLaserBlockEntity) {
    }

    public boolean getPoweredState() {
        return getBlockState().getValue(HighEnergyLaserBlock.POWERED);
    }

    public boolean isSwitchedOn() {
        return !getPoweredState() && !isOverload();
    }

    public int getLaserColor() {
        return HIGH_ENERGY_LASER_COLOR;
    }
}
