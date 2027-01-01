package icu.takeneko.nekoplus.foundation.ui.widgets;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.IBindable;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.IBinding;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.IDataSource;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.gui.util.UISoundUtils;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import dev.anvilcraft.lib.v2.util.MathUtil;
import dev.dubhe.anvilcraft.client.init.ModShaders;
import dev.dubhe.anvilcraft.client.support.RenderSupport;
import dev.dubhe.anvilcraft.util.VertexConsumerWithPose;
import icu.takeneko.nekoplus.content.tile.logic.fpg.PinMode;
import icu.takeneko.nekoplus.util.ClientSupport;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Objects;
import java.util.Optional;

public class FourDirectionBlockDisplayElement extends UIElement {

    @Getter
    private final EnumMap<ColorDirection, DirectionEntry> entries = new EnumMap<>(ColorDirection.class);
    @Getter
    private BlockState blockState = Blocks.FURNACE.defaultBlockState();
    @Getter
    private @Nullable BlockEntity blockEntity = null;
    private float yRot0;

    private static final RandomSource RANDOM = RandomSource.createNewThreadLocalInstance();

    public FourDirectionBlockDisplayElement() {
        this.layout(l -> l.minHeight(110));
        for (ColorDirection value : ColorDirection.values()) {
            DirectionEntry entry = new DirectionEntry();
            entries.put(value, entry);
            addChild(entry.ioState);
        }
        updateYRot(0);
        addEventListener(UIEvents.MOUSE_DOWN, this::onMouseDown);
    }

    private void onMouseDown(UIEvent uiEvent) {
        float x = getPositionX();
        float y = getPositionY();
        float width = getContentWidth();
        float height = getContentHeight();
        float horizontalCenter = x + width / 2;
        float verticalCenter = y + height / 2;
        if (uiEvent.button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        Vector2f position = new Vector2f(uiEvent.x, uiEvent.y);
        Optional<DirectionEntry> optional = entries.values().stream()
            .filter(it -> position.distance(it.position.x + horizontalCenter, it.position.y + verticalCenter) <= 10)
            .findFirst();
        optional.ifPresent(entry -> {
            entry.callback.run();
            UISoundUtils.playButtonClickSound();
        });
    }

    public FourDirectionBlockDisplayElement block(BlockState blockState, @Nullable BlockEntity blockEntity) {
        this.blockState = blockState;
        this.blockEntity = blockEntity;
        return this;
    }

    public FourDirectionBlockDisplayElement yRot0(float yRot0) {
        this.yRot0 = yRot0;
        return this;
    }

    public FourDirectionBlockDisplayElement bindIOState(ColorDirection direction, @Nullable IBinding<PinMode> binding) {
        entries.get(direction).ioState.bind(binding);
        return this;
    }

    public FourDirectionBlockDisplayElement setOnClickListener(ColorDirection direction, Runnable callback) {
        entries.get(direction).callback = callback;
        return this;
    }

    public void updateYRot(float clientRotation) {
        for (ColorDirection value : ColorDirection.values()) {
            float calculated = value.defaultYRot() + yRot0 + clientRotation;
            entries.get(value).rotationY = calculated;
            entries.get(value).position = MathUtil.rotationDegrees(new Vector2f(0, 45), -calculated);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawContents(GUIContext guiContext) {
        super.drawContents(guiContext);
        managedDraw(guiContext);
    }

    @OnlyIn(Dist.CLIENT)
    private void managedDraw(GUIContext guiContext) {
        Entity cameraEntity = guiContext.mc.getCameraEntity();
        if (cameraEntity == null) {
            return;
        }
        float x = getPositionX();
        float y = getPositionY();
        float width = getContentWidth();
        float height = getContentHeight();
        float horizontalCenter = x + width / 2;
        float verticalCenter = y + height / 2;
        float yRot = cameraEntity.getYRot();
        float xRot = Mth.clamp(cameraEntity.getXRot(), 38, 90);

        updateYRot(yRot);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();

        renderRing(
            guiContext.graphics,
            horizontalCenter,
            verticalCenter,
            0x77000000,
            -1.25f,
            32
        );

        renderRing(
            guiContext.graphics,
            horizontalCenter,
            verticalCenter,
            0xFFEDEDED,
            32.25f,
            33f
        );

        BlockPos renderPos = blockEntity != null ? blockEntity.getBlockPos() : BlockPos.ZERO;
        renderRotatedBlock(
            guiContext.pose.pose,
            blockState,
            horizontalCenter,
            verticalCenter,
            100,
            32f,
            xRot,
            yRot,
            6 / 16f,
            renderPos,
            guiContext.mc
        );

        RenderSystem.enableBlend();

        PoseStack poseStack = guiContext.pose.pose;
        poseStack.pushPose();
        poseStack.translate(horizontalCenter, verticalCenter, 0);

        for (ColorDirection value : ColorDirection.values()) {
            DirectionEntry entry = entries.get(value);
            if (entry.ioState.getMode() == PinMode.DISABLE) {
                continue;
            }
            boolean isOutput = entry.ioState.getMode() == PinMode.OUTPUT;
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(-entry.rotationY));
            poseStack.translate(0, 33f, 0);
            renderIOState(poseStack, isOutput, value.color() | 0xFF000000);
            poseStack.popPose();
        }

        poseStack.popPose();

        entries.forEach((colorDirection, entry) -> {
            float rX = entry.position.x + horizontalCenter;
            float rY = entry.position.y + verticalCenter;
            renderRing(
                guiContext.graphics,
                rX,
                rY,
                colorDirection.color() | 0xFF000000,
                -1.25f,
                7
            );
        });
    }

    @OnlyIn(Dist.CLIENT)
    private void renderIOState(
        PoseStack poseStack,
        boolean isOutput,
        int color
    ) {
        Matrix4f matrix4f = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.begin(
            VertexFormat.Mode.TRIANGLES,
            DefaultVertexFormat.POSITION_COLOR
        );
        if (isOutput) {
            bufferBuilder.addVertex(matrix4f, 0, 2.5f, 10).setColor(color);
            bufferBuilder.addVertex(matrix4f, 2.5f, -2.5f, 10).setColor(color);
            bufferBuilder.addVertex(matrix4f, -2.5f, -2.5f, 10).setColor(color);
        } else {
            bufferBuilder.addVertex(matrix4f, 0, -2.5f, 10).setColor(color);
            bufferBuilder.addVertex(matrix4f, -2.5f, 2.5f, 10).setColor(color);
            bufferBuilder.addVertex(matrix4f, 2.5f, 2.5f, 10).setColor(color);
        }

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
    }

    @OnlyIn(Dist.CLIENT)
    private void renderRotatedBlock(
        PoseStack poseStack,
        BlockState block,
        float x,
        float y,
        float z,
        float scale,
        float xRot,
        float yRot,
        float blockVisualHeight,
        BlockPos blockPos,
        Minecraft minecraft
    ) {
        BlockAndTintGetter fullBrightLevel = ClientSupport.getFullBrightLevel();
        if (fullBrightLevel == null) {
            return;
        }
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
        poseStack.pushPose();
        poseStack.translate(-16, 16, 0);
        poseStack.translate(x, y, z);
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(new Matrix4f().scaling(1, -1, 1));
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.translate(0f, (float) -Math.cos(Math.toRadians(xRot)) * blockVisualHeight / 2, 0f);
        poseStack.mulPose(Axis.XP.rotationDegrees(xRot));
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot + 180f));
        poseStack.translate(-0.5f, 0, -0.5f);

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        FluidState fluidState = block.getFluidState();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();

        RenderSystem.setupGui3DDiffuseLighting(RenderSupport.L1, RenderSupport.L2);
        BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel model = blockRenderDispatcher.getBlockModel(block);
        for (RenderType renderType : model.getRenderTypes(block, RANDOM, ModelData.EMPTY)) {
            VertexConsumer bufferBuilder = buffers.getBuffer(renderType);
            blockRenderDispatcher.renderBatched(
                block,
                blockPos,
                fullBrightLevel,
                poseStack,
                bufferBuilder,
                true,
                RANDOM,
                ModelData.EMPTY,
                renderType
            );
        }
        buffers.endLastBatch();
        if (!fluidState.isEmpty()) {
            BlockState renderState = block;
            if (renderState.getBlock() instanceof LiquidBlock) {
                renderState = renderState.setValue(LiquidBlock.LEVEL, renderState.getFluidState().getAmount());
            }
            blockRenderDispatcher.renderLiquid(
                blockPos,
                fullBrightLevel,
                new VertexConsumerWithPose(
                    buffers.getBuffer(ItemBlockRenderTypes.getRenderLayer(fluidState)),
                    poseStack.last(),
                    BlockPos.ZERO
                ),
                renderState,
                fluidState
            );
            buffers.endLastBatch();
        }
        if (blockEntity != null && blockEntity.getBlockState().is(block.getBlock())) {
            BlockEntityRenderer<BlockEntity> renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer != null) {
                Level originalLevel = blockEntity.getLevel();
                BlockState originalBlockState = blockEntity.getBlockState();
                blockEntity.setBlockState(block);
                renderer.render(
                    blockEntity,
                    partialTick,
                    poseStack,
                    buffers,
                    LightTexture.FULL_BLOCK,
                    OverlayTexture.NO_OVERLAY
                );
                if (originalLevel != null) {
                    blockEntity.setLevel(originalLevel);
                }
                blockEntity.setBlockState(originalBlockState);
            }
        }
        poseStack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    public static void renderRing(
        GuiGraphics guiGraphics,
        float centerX,
        float centerY,
        int color,
        float innerDiameter,
        float outerDiameter
    ) {
        PoseStack poseStack = guiGraphics.pose();
        Matrix4f matrix4f = poseStack.last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_COLOR
        );
        float x1 = centerX - outerDiameter - 5;
        float y1 = centerY - outerDiameter - 5;
        float x2 = centerX + outerDiameter + 5;
        float y2 = centerY + outerDiameter + 5;
        bufferBuilder.addVertex(matrix4f, x1, y1, 10).setColor(color);
        bufferBuilder.addVertex(matrix4f, x1, y2, 10).setColor(color);
        bufferBuilder.addVertex(matrix4f, x2, y2, 10).setColor(color);
        bufferBuilder.addVertex(matrix4f, x2, y1, 10).setColor(color);

        Window window = Minecraft.getInstance().getWindow();
        float guiScale = (float) window.getGuiScale();
        RenderSystem.setShader(ModShaders::getRingShader);

        ShaderInstance shader = ModShaders.getRingShader();
        shader.safeGetUniform("Center").set(centerX * guiScale, window.getHeight() - centerY * guiScale);
        shader.safeGetUniform("InnerDiameter").set(innerDiameter * guiScale);
        shader.safeGetUniform("OuterDiameter").set(outerDiameter * guiScale);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        BufferUploader.drawWithShader(Objects.requireNonNull(bufferBuilder.build()));
    }

    public enum ColorDirection {
        RED, GREEN, BLUE, WHITE;

        public int color() {
            return switch (this) {
                case RED -> 0xF35C5B;
                case GREEN -> 0x5CF35B;
                case BLUE -> 0x5CF3F2;
                case WHITE -> 0xF3F3F2;
            };
        }

        public int defaultYRot() {
            return switch (this) {
                case RED -> 90;
                case GREEN -> 180;
                case BLUE -> 270;
                case WHITE -> 0;
            };
        }
    }

    public static class BoundIODirectionUIStub extends UIElement implements IBindable<PinMode> {

        @Getter
        private PinMode mode = PinMode.DISABLE;

        @Override
        public PinMode getValue() {
            return mode;
        }

        @Override
        public IDataSource<PinMode> setValue(@Nullable PinMode value) {
            if (value == null) {
                mode = PinMode.DISABLE;
                return this;
            }
            mode = value;
            return this;
        }
    }

    public static class DirectionEntry {
        public float rotationY = 0;
        public Runnable callback = DirectionEntry::emptyCallback;
        public Vector2f position = new Vector2f(0, 42);
        public final BoundIODirectionUIStub ioState = new BoundIODirectionUIStub();

        private static void emptyCallback() {
        }
    }
}
