package icu.takeneko.nekoplus.mixin.minecraft;

import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPSoundEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.LevelEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Shadow
    private @Nullable ClientLevel level;

    @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
    public void nekoplus$handleCatAnvilLevelEvent(int eventType, BlockPos pos, int data, CallbackInfo ci) {
        if (this.level != null && this.level.getBlockState(pos).is(NPBlocks.CAT_ANVIL)) {
            switch (eventType) {
                case LevelEvent.SOUND_ANVIL_BROKEN -> {
                    this.level.playLocalSound(
                        pos,
                        NPSoundEvents.CAT_ANVIL_BREAK.get(),
                        SoundSource.BLOCKS,
                        1f,
                        1f,
                        false
                    );
                    ci.cancel();
                }
                case LevelEvent.SOUND_ANVIL_LAND -> ci.cancel();
                case LevelEvent.SOUND_ANVIL_USED -> {
                    this.level.playLocalSound(
                        pos,
                        NPSoundEvents.CAT_ANVIL_USE.get(),
                        SoundSource.BLOCKS,
                        1f,
                        1f,
                        false
                    );
                    ci.cancel();
                }
            }
        }
    }
}
