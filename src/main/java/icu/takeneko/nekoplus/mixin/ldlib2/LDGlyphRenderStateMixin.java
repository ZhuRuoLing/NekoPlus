package icu.takeneko.nekoplus.mixin.ldlib2;

import com.lowdragmc.lowdraglib2.client.font.LDGlyphRenderState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.anvilcraft.lib.v2.font.ALFPipelines;
import dev.anvilcraft.lib.v2.font.sdf.SdfBakedGlyph;
import dev.anvilcraft.lib.v2.rendering.state.LibGuiElementRenderState;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.render.TextureSetup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LDGlyphRenderState.class)
public abstract class LDGlyphRenderStateMixin implements LibGuiElementRenderState {
    @Shadow
    @Final
    private RenderPipeline pipeline;

    @Shadow
    @Final
    private GpuTextureView textureView;

    @Inject(
        method = "textureSetup(Lnet/minecraft/client/gui/font/TextRenderable;)Lnet/minecraft/client/gui/render/TextureSetup;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void nekoplus$useSdfTexture(TextRenderable renderable, CallbackInfoReturnable<TextureSetup> cir) {
        if (renderable instanceof SdfBakedGlyph.Renderable glyph) {
            cir.setReturnValue(TextureSetup.singleTexture(
                glyph.textureView(),
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)
            ));
        }
    }

    @Override
    public void executeDrawAfterSetPipeline(RenderPass renderPass) {
        if (this.pipeline == ALFPipelines.SDF_TEXT) {
            renderPass.bindTexture(
                "DiffuseSampler",
                this.textureView,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)
            );
        }
    }
}
