package icu.takeneko.nekoplus.mixin.anvilcraft.overclocking;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.dubhe.anvilcraft.block.ChargerBlock;
import dev.dubhe.anvilcraft.block.entity.ChargerBlockEntity;
import icu.takeneko.nekoplus.config.NPConfig;
import icu.takeneko.nekoplus.foundation.block.tile.NPOverclockablePowerConsumer;
import icu.takeneko.nekoplus.internal.ChargerBlockEntityInternals;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings({"AddedMixinMembersNamePattern", "OverwriteAuthorRequired"})
@Mixin(ChargerBlockEntity.class)
public abstract class ChargerBlockEntityMixin
    extends BlockEntity
    implements ChargerBlockEntityInternals.Extension, NPOverclockablePowerConsumer {

    @Shadow
    private int timeLeft;

    @Shadow
    public abstract BlockPos getPos();

    @Shadow
    private int powerValue;

    @Shadow
    private int feCooldown;

    @Unique
    private int np$efficency = 1;

    @Unique
    private boolean np$ocEnabled = false;

    public ChargerBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @WrapOperation(
        method = "tick",
        at = @At(
            value = "FIELD",
            target = "Ldev/dubhe/anvilcraft/block/entity/ChargerBlockEntity;feCooldown:I",
            opcode = Opcodes.PUTFIELD,
            ordinal = 1
        )
    )
    private void handleMinusFeCd(ChargerBlockEntity instance, int value, Operation<Void> original) {
        original.call(instance, Mth.clamp(this.feCooldown - np$efficency, 0, Integer.MAX_VALUE));
    }

    @WrapOperation(
        method = "tick",
        at = @At(
            value = "FIELD",
            target = "Ldev/dubhe/anvilcraft/block/entity/ChargerBlockEntity;timeLeft:I",
            opcode = Opcodes.PUTFIELD,
            ordinal = 2
        )
    )
    private void handleMinusTl(ChargerBlockEntity instance, int value, Operation<Void> original) {
        original.call(instance, Mth.clamp(this.timeLeft - np$efficency, 0, Integer.MAX_VALUE));
    }

    @Inject(
        method = "saveAdditional",
        at = @At("HEAD")
    )
    void saveNP(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        tag.putBoolean("oc_enabled", np$ocEnabled);
    }

    @Inject(
        method = "loadAdditional",
        at = @At("HEAD")
    )
    void loadNP(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        this.np$ocEnabled = tag.getBoolean("oc_enabled");
    }

    @Override
    public void setEfficiency(int value) {
        np$efficency = value;
    }

    @Override
    public int getBaseOverclockCost() {
        return getBaseInputPower();
    }

    @Override
    public int maxOverclockRatio() {
        return NPConfig.CHARGER_MAX_OVERCLOCK_RATIO.getAsInt();
    }

    @Override
    public boolean isOverclockable() {
        return np$ocEnabled && isGridWorking() && timeLeft > 0 && !getBlockState().getValue(ChargerBlock.POWERED);
    }

    @Override
    public void setOverload(boolean value) {
        if (getCurrentLevel() != null) {
            getCurrentLevel().setBlockAndUpdate(getPos(), getBlockState().setValue(ChargerBlock.OVERLOAD, value));
        }
    }

    @Override
    public boolean isOverload() {
        if (level == null) return false;
        return level.getBlockState(getPos()).getValue(ChargerBlock.OVERLOAD);
    }

    @Override
    public int getBaseInputPower() {
        return (!this.getBlockState().getValue(ChargerBlock.POWERED)) ? -powerValue : 0;
    }

    @Overwrite
    @Override
    public int getInputPower() {
        return NPOverclockablePowerConsumer.super.getInputPower();
    }

    @Override
    public int getOverclockedInputPower() {
        return getBaseInputPower() * np$efficency;
    }

    @Override
    public void toggleOverclock() {
        this.np$ocEnabled = !this.np$ocEnabled;
        setChanged();
    }

    @Override
    public boolean isOverclockEnabled() {
        return np$ocEnabled;
    }

    @Override
    public int currentOverclockRatio() {
        return np$efficency;
    }
}
