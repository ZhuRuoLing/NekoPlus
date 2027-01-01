package icu.takeneko.nekoplus.mixin.anvilcraft.laser;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.dubhe.anvilcraft.client.renderer.laser.LaserCompiler;
import dev.dubhe.anvilcraft.client.renderer.laser.LaserState;
import dev.dubhe.anvilcraft.util.BlockMiningEffect;
import icu.takeneko.nekoplus.block.tile.HighEnergyLaserBlockEntity;
import icu.takeneko.nekoplus.internal.LaserRendererInternals;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LaserCompiler.class)
public class LaserCompilerMixin {
    @Unique
    private static final float[] NEKOPLUS$HE_LASER_RGB = new float[]{
        ((HighEnergyLaserBlockEntity.HIGH_ENERGY_LASER_COLOR >> 16) & 0xFF) / 255.0f,
        ((HighEnergyLaserBlockEntity.HIGH_ENERGY_LASER_COLOR >> 8) & 0xFF) / 255.0f,
        (HighEnergyLaserBlockEntity.HIGH_ENERGY_LASER_COLOR & 0xFF) / 255.0f
    };

    @Shadow
    @Final
    public static float[] LASER_WIDTH;

    @Inject(
        method = "laserWidth(Ldev/dubhe/anvilcraft/client/renderer/laser/LaserState;)F",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void handleHELaserWidth(LaserState state, CallbackInfoReturnable<Float> cir) {
        if (LaserRendererInternals.hasPureHELaserSource(state.blockEntity())) {
            cir.setReturnValue(LASER_WIDTH[Math.clamp(state.laserLevel() / 64, 1, 64)] + 0.001F);
        }
    }

    @WrapOperation(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Ldev/dubhe/anvilcraft/client/renderer/laser/LaserCompiler;renderBox(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;FFFFFFFLnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;[F)V",
            ordinal = 0
        )
    )
    private static void overridePureHELaserCoreColor(
        VertexConsumer consumer,
        PoseStack.Pose pose,
        float minX,
        float minY,
        float minZ,
        float maxX,
        float maxY,
        float maxZ,
        float alpha,
        TextureAtlasSprite laserSprite,
        TextureAtlasSprite concreteSprite,
        float[] color,
        Operation<Void> original,
        @Local(argsOnly = true) LaserState state
    ) {
        float[] effectiveColor = !state.gamma() && LaserRendererInternals.hasPureHELaserSource(state.blockEntity())
            ? NEKOPLUS$HE_LASER_RGB
            : color;
        original.call(
            consumer,
            pose,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ,
            alpha,
            laserSprite,
            concreteSprite,
            effectiveColor
        );
    }

    @WrapOperation(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Ldev/dubhe/anvilcraft/client/renderer/laser/LaserCompiler;renderBox(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;FFFFFFFLnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;[F)V",
            ordinal = 1
        )
    )
    private static void overridePureHELaserOuterColor(
        VertexConsumer consumer,
        PoseStack.Pose pose,
        float minX,
        float minY,
        float minZ,
        float maxX,
        float maxY,
        float maxZ,
        float alpha,
        TextureAtlasSprite laserSprite,
        TextureAtlasSprite concreteSprite,
        float[] color,
        Operation<Void> original,
        @Local(argsOnly = true) LaserState state
    ) {
        boolean overrideOuter = !state.gamma()
            && LaserRendererInternals.hasPureHELaserSource(state.blockEntity())
            && state.lensType().getMiningEffect() == BlockMiningEffect.NORMAL;
        float[] effectiveColor = overrideOuter ? NEKOPLUS$HE_LASER_RGB : color;
        original.call(
            consumer,
            pose,
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ,
            alpha,
            laserSprite,
            concreteSprite,
            effectiveColor
        );
    }
}
