package icu.takeneko.nekoplus.integration.ageratum.component;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lib.v2.util.Lazy;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDRenderContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDTextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class MDHugeItemComponent extends MDComponent {
    private static final int BASE_SIZE = 64;
    private final Lazy<ItemStack> stack;
    private final int preferredSize;

    private MDHugeItemComponent(Lazy<ItemStack> stack, int preferredSize) {
        super(FormattedText.EMPTY);
        this.stack = stack;
        this.preferredSize = preferredSize;
    }

    public static MDComponent parse(MDExtensionContext context) {
        String id = context.params().getOrDefault("id", "");
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null || !BuiltInRegistries.ITEM.containsKey(location)) {
            return new MDTextComponent("[huge_item: " + id + "]");
        }
        return new MDHugeItemComponent(
            new Lazy<>(() -> BuiltInRegistries.ITEM.get(location).getDefaultInstance()),
            sizeForHeading(context.params().getOrDefault("size", "1"))
        );
    }

    private static int sizeForHeading(String level) {
        float scale = switch (level) {
            case "2" -> 1.5f;
            case "3" -> 1.17f;
            case "4" -> 1.0f;
            case "5" -> 0.83f;
            default -> 2.0f;
        };
        return Math.round(BASE_SIZE * scale);
    }

    @Override
    public int getPreferredWidth(Minecraft minecraft, int maxX, int maxY) {
        return Math.clamp(maxX, 0, preferredSize);
    }

    @Override
    public int getHeight(Minecraft minecraft, int maxX, int maxY) {
        return getPreferredWidth(minecraft, maxX, maxY);
    }

    @Override
    public void render(MDRenderContext context) {
        int size = getPreferredWidth(context.minecraft(), context.maxX(), context.maxY());
        if (size == 0 || stack.get().isEmpty()) {
            return;
        }

        GuiGraphics graphics = context.graphics();
        PoseStack pose = graphics.pose();
        pose.pushPose();
        try {
            float itemScale = size / 16.0f;
            pose.scale(itemScale, itemScale, 1.0f);
            graphics.renderItem(stack.get(), 0, 0);
        } finally {
            pose.popPose();
        }
        if (isHover(0, 0, size, size, context.mouseX(), context.mouseY())) {
            context.addTooltip(stack.get());
        }
    }
}
