package icu.takeneko.nekoplus.mixin.anvilcraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.dubhe.anvilcraft.client.event.SubmitGeometryEventListener;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SubmitGeometryEventListener.class)
public abstract class SubmitGeometryEventListenerMixin {
    @ModifyExpressionValue(
        method = "registerAffectRange",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getBlockPos()Lnet/minecraft/core/BlockPos;")
    )
    private static BlockPos resolvePoleBase(BlockPos pos, @Local(argsOnly = true) Player player) {
        BlockState state = player.level().getBlockState(pos);
        return state.getBlock() instanceof GenericNetworkingPoleBlock pole ? pole.getMainPartPos(pos, state) : pos;
    }
}
