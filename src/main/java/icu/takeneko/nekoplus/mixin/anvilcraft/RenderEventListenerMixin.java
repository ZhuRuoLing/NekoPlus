package icu.takeneko.nekoplus.mixin.anvilcraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.dubhe.anvilcraft.client.event.RenderEventListener;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderEventListener.class)
public abstract class RenderEventListenerMixin {
    @ModifyExpressionValue(
        method = "registerAffectRange",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getBlockPos()Lnet/minecraft/core/BlockPos;")
    )
    private static BlockPos resolvePoleBase(BlockPos pos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return pos;
        }
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof GenericNetworkingPoleBlock pole ? pole.getMainPartPos(pos, state) : pos;
    }
}
