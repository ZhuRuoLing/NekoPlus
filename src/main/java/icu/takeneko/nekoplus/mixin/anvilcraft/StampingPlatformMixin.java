package icu.takeneko.nekoplus.mixin.anvilcraft;

import dev.dubhe.anvilcraft.block.StampingPlatformBlock;
import icu.takeneko.nekoplus.internal.StampingPlatformsInternals;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StampingPlatformBlock.class)
public abstract class StampingPlatformMixin extends Block {
    protected StampingPlatformMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void nekoplus$defaultLaserState(Properties properties, CallbackInfo ci) {
        registerDefaultState(defaultBlockState().setValue(StampingPlatformsInternals.LASER_TARGETED, false));
    }

    @Inject(
        method = "createBlockStateDefinition",
        at = @At("RETURN")
    )
    private void addLaserTargetedState(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(StampingPlatformsInternals.LASER_TARGETED);
    }
}
