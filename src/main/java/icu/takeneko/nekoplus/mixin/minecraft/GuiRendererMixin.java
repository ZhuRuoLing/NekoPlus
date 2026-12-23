package icu.takeneko.nekoplus.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
    @Unique
    private static final Identifier nekoplus$anvilLibSdfText = Identifier.fromNamespaceAndPath("anvillib_font", "sdf_text");

    @ModifyExpressionValue(method = "executeDraw", at = @At(value = "CONSTANT", args = "stringValue=Sampler0"))
    private String nekoplus$bindAnvilLibSampler(String sampler, @Local RenderPipeline pipeline) {
        return nekoplus$anvilLibSdfText.equals(pipeline.getLocation()) ? "DiffuseSampler" : sampler;
    }
}
