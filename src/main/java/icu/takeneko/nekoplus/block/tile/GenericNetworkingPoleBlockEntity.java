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
import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GenericNetworkingPoleBlockEntity extends NPSynedBlockEntity implements IPowerTransmitter, IHasAffectRange, NPUIBlock.Provider {
    private static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(GenericNetworkingPoleBlockEntity.class);

    private static final StreamCodec<ByteBuf, Vec3> VEC3_STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, Vec3::x,
        ByteBufCodecs.DOUBLE, Vec3::y,
        ByteBufCodecs.DOUBLE, Vec3::z,
        Vec3::new
    );

    private static final StreamCodec<ByteBuf, Vec3i> VEC3I_STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, Vec3i::getX,
        ByteBufCodecs.VAR_INT, Vec3i::getY,
        ByteBufCodecs.VAR_INT, Vec3i::getZ,
        Vec3i::new
    );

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
                VEC3_STREAM_CODEC, PowerRange::offset,
                VEC3I_STREAM_CODEC, PowerRange::size,
                PowerRange::new
            ))
            .copyMark(range -> range)
            .build();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        Tag sizeTag = tag.get("PowerSize");
        if (sizeTag != null) {
            Vec3i.CODEC.parse(NbtOps.INSTANCE, sizeTag).result().ifPresent(size -> {
                Tag offsetTag = tag.get("PowerOffset");
                Vec3 offset = offsetTag != null
                    ? Vec3.CODEC.parse(NbtOps.INSTANCE, offsetTag).result().orElse(Vec3.ZERO)
                    : Vec3.ZERO;
                setPowerRange(offset, size);
            });
        }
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
