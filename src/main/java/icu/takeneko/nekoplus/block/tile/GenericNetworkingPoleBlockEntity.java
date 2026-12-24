package icu.takeneko.nekoplus.block.tile;

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.syncdata.accessor.direct.CustomDirectAccessor;
import com.lowdragmc.lowdraglib2.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib2.syncdata.annotation.ManagedCodec;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib2.syncdata.field.ManagedFieldHolder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.api.power.IPowerTransmitter;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import dev.dubhe.anvilcraft.api.tooltip.providers.IHasAffectRange;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import icu.takeneko.nekoplus.foundation.block.tile.NPSynedBlockEntity;
import icu.takeneko.nekoplus.foundation.block.tile.NPUIBlock;
import icu.takeneko.nekoplus.foundation.ui.NPUI;
import icu.takeneko.nekoplus.ui.GenericNetworkingPoleUI;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GenericNetworkingPoleBlockEntity extends NPSynedBlockEntity implements IPowerTransmitter, IHasAffectRange, NPUIBlock.Provider {
    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(GenericNetworkingPoleBlockEntity.class);

    @Getter
    @Setter
    private @Nullable PowerGrid grid;

    @Getter
    @Persisted
    @DescSynced
    @ManagedCodec("powerRangeAccessor")
    private PowerRange powerRange = new PowerRange(Vec3.ZERO, defaultPowerSize());

    public GenericNetworkingPoleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return getLevel();
    }

    @Override
    public BlockPos getPos() {
        return getBlockPos().offset(Vertical3PartHalf.TOP.getOffset());
    }

    @Override
    public void gridTick() {
        flushState(getLevel(), getBlockPos());
    }

    @Override
    public int getRange() {
        Vec3i size = powerRange.size();
        return Math.max(size.getX(), Math.max(size.getY(), size.getZ())) / 2;
    }

    @Override
    public AABB getShape() {
        Vec3i size = powerRange.size();
        Vec3 center = Vec3.atCenterOf(getPos()).add(powerRange.offset());
        return AABB.ofSize(center, size.getX(), size.getY(), size.getZ());
    }

    public void setPowerRange(Vec3 offset, Vec3i size) {
        PowerRange next = new PowerRange(offset, size);
        if (next.equals(powerRange)) return;

        boolean connected = grid != null;
        if (connected) PowerGrid.removeComponent(this);
        powerRange = next;
        if (connected) PowerGrid.addComponent(this);
        setChanged();
    }

    private static Vec3i defaultPowerSize() {
        int side = AnvilCraft.CONFIG.machines.powerTransmitterRange * 2 + 1;
        return new Vec3i(side, side, side);
    }

    @Override
    public AABB shape() {
        return getShape();
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private static CustomDirectAccessor<PowerRange> powerRangeAccessor() {
        return CustomDirectAccessor.builder(PowerRange.class)
            .codec(RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("offset").forGetter(PowerRange::offset),
                Vec3i.CODEC.fieldOf("size").forGetter(PowerRange::size)
            ).apply(instance, PowerRange::new)))
            .streamCodec(StreamCodec.composite(
                Vec3.STREAM_CODEC, PowerRange::offset,
                Vec3i.STREAM_CODEC, PowerRange::size,
                PowerRange::new
            ))
            .copyMark(range -> range)
            .build();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("PowerSize", Vec3i.CODEC).ifPresent(size ->
            setPowerRange(input.read("PowerOffset", Vec3.CODEC).orElse(Vec3.ZERO), size)
        );
    }

    @Override
    public ModularUI getModularUI(BlockUIMenuType.BlockUIHolder holder) {
        return NPUI.of(new GenericNetworkingPoleUI(this), holder);
    }

    public record PowerRange(Vec3 offset, Vec3i size) {
        public PowerRange {
            int max = maxSize();
            size = new Vec3i(
                Math.clamp(size.getX(), 1, max),
                Math.clamp(size.getY(), 1, max),
                Math.clamp(size.getZ(), 1, max)
            );
            offset = new Vec3(
                clampOffset(offset.x(), size.getX()),
                clampOffset(offset.y(), size.getY()),
                clampOffset(offset.z(), size.getZ())
            );
        }

        public static int maxSize() {
            return AnvilCraft.CONFIG.machines.remotePowerTransmitterRange * 2 + 1;
        }

        private static double clampOffset(double offset, int size) {
            int maxHalfSteps = size - 1;
            return Math.clamp(Math.round(offset * 2), -maxHalfSteps, maxHalfSteps) / 2.0;
        }
    }
}
