package icu.takeneko.nekoplus.all;

import net.minecraft.client.gui.GuiPipeline;

public class NPGuiPipelines {
    public static final GuiPipeline POSITION_COLOR_TRIANGLES = GuiPipeline.of(() -> NPRenderPipelines.POSITION_COLOR_TRIANGLES);
    public static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
}
