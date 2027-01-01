package icu.takeneko.nekoplus.client.renderer.tesr;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import icu.takeneko.nekoplus.block.tile.AnimatedItemDisplayTableBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AnimatedItemDisplayTableRenderer implements BlockEntityRenderer<AnimatedItemDisplayTableBlockEntity> {
    private final ItemRenderer itemRenderer;

    public AnimatedItemDisplayTableRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        AnimatedItemDisplayTableBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        ItemStack displayItem = blockEntity.getDisplayItem();
        if (displayItem.isEmpty()) {
            return;
        }
        float rotation = Mth.lerp(partialTick, blockEntity.getPreviousRotation(), blockEntity.getRotation());
        float scale = Mth.lerp(partialTick, blockEntity.getPreviousScale(), blockEntity.getScale());
        float stretch = Mth.lerp(partialTick, blockEntity.getPreviousStretch(), blockEntity.getStretch());

        BakedModel model = this.itemRenderer.getModel(displayItem, blockEntity.getLevel(), null, 42);
        ItemTransform groundTransform = model.getTransforms().ground;
        float minY = groundTransform == ItemTransform.NO_TRANSFORM
            ? -0.5f
            : groundTransform.translation.y - 0.5f * groundTransform.scale.y;

        poseStack.pushPose();
        float verticalScale = scale * stretch;
        float horizontalScale = scale / (float) Math.sqrt(stretch);
        double heightOffset = -minY * verticalScale;
        poseStack.translate(0.5, (14.0 + 2.0) / 16.0 + heightOffset, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.scale(horizontalScale, verticalScale, horizontalScale);
        this.itemRenderer.render(
            displayItem,
            ItemDisplayContext.GROUND,
            false,
            poseStack,
            bufferSource,
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
            model
        );
        poseStack.popPose();
    }
}
