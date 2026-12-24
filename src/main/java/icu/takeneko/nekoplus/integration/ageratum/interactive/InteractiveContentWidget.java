package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUIClientAccess;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUIWidget;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public final class InteractiveContentWidget {
    private final ModularUI ui;
    private final ModularUIWidget widget;
    private int layoutWidth;
    private int layoutHeight;
    private int width;
    private int height;
    private float scale = 1;
    private double lastMouseX = Double.NaN;
    private double lastMouseY = Double.NaN;
    private @Nullable MouseButtonEvent pressed;

    InteractiveContentWidget(UI content) {
        this.ui = new ModularUI(content);
        this.ui.setTickWhileRending(true);
        this.ui.setAllowDebugMode(false);
        this.widget = ModularUIClientAccess.getWidget(this.ui);
    }

    void layout(int availableWidth, int availableHeight) {
        if (this.layoutWidth == availableWidth && this.layoutHeight == availableHeight) return;
        this.ui.init(availableWidth, availableHeight);
        this.layoutWidth = availableWidth;
        this.layoutHeight = availableHeight;
        float uiWidth = this.ui.getWidth();
        float uiHeight = this.ui.getHeight();
        this.scale = uiWidth > availableWidth ? availableWidth / uiWidth : 1;
        this.width = Math.min(availableWidth, (int) Math.ceil(uiWidth * this.scale));
        this.height = (int) Math.ceil(uiHeight * this.scale);

    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public void extractRenderState(MDRenderContext context) {
        if (this.width <= 0 || this.height <= 0) return;
        GuiGraphicsExtractor graphics = context.graphics();
        Minecraft minecraft = context.minecraft();
        int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
        int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        GUIContext clipContext = GUIContext.of(graphics, mouseX, mouseY, partialTick);
        clipContext.enableScissor(0, 0, this.width, this.height);
        try {
            ScreenRectangle clip = clipContext.peekScissor();
            if (clip != null && (clip.width() == 0 || clip.height() == 0)) {
                this.updateHover(0, 0, mouseX, mouseY, false);
                return;
            }
            boolean hovered = this.contains(context.mouseX(), context.mouseY()) && graphics.containsPointInScissor(mouseX, mouseY);
            Matrix3x2fStack pose = graphics.pose();
            pose.pushMatrix();
            try {
                pose.scale(this.scale);
                pose.translate(-this.ui.getLeftPos(), -this.ui.getTopPos());
                if (!pose.equals(this.ui.getLastDrawPose(), 0f)) {
                    this.ui.ui.rootElement.clearPoseCache();
                }
                if (hovered) {
                    this.widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
                } else {
                    this.widget.extractRenderState(graphics, Integer.MAX_VALUE, Integer.MAX_VALUE, partialTick);
                }
            } finally {
                pose.popMatrix();
            }
            this.dispatchMouseMove(mouseX, mouseY);
        } finally {
            clipContext.disableScissor();
        }
    }

    public boolean mouseClicked(double x, double y, MouseButtonEvent event, boolean doubleClick) {
        if (this.pressed != null) return false;
        this.updateHover(x, y, event.x(), event.y(), true);
        if (!this.widget.mouseClicked(event, doubleClick)) return false;
        this.pressed = event;
        return true;
    }

    public boolean mouseDragged(double x, double y, MouseButtonEvent event, double dragX, double dragY, boolean overContent) {
        if (this.pressed == null || this.pressed.button() != event.button()) return false;
        this.updateHover(x, y, event.x(), event.y(), overContent);
        this.widget.mouseDragged(event, dragX, dragY);
        return true;
    }

    public boolean mouseReleased(double x, double y, MouseButtonEvent event, boolean overContent) {
        if (this.pressed == null || this.pressed.button() != event.button()) return false;
        this.pressed = null;
        this.updateHover(x, y, event.x(), event.y(), overContent);
        this.widget.mouseReleased(event);
        return true;
    }

    public boolean mouseScrolled(double x, double y, double screenX, double screenY, double delta) {
        if (!this.contains(x, y)) return false;
        this.updateHover(x, y, screenX, screenY, true);
        return this.widget.mouseScrolled(screenX, screenY, 0, delta);
    }

    private boolean contains(double x, double y) {
        return x >= 0 && y >= 0 && x < this.width && y < this.height;
    }

    private void updateHover(double x, double y, double screenX, double screenY, boolean overContent) {
        if (overContent && this.contains(x, y)) {
            this.ui.refreshHoveredElement(
                (float) (x / this.scale + this.ui.getLeftPos()), (float) (y / this.scale + this.ui.getTopPos())
            );
        } else {
            this.ui.refreshHoveredElement(Float.MAX_VALUE, Float.MAX_VALUE);
        }
        this.dispatchMouseMove(screenX, screenY);
    }

    private void dispatchMouseMove(double x, double y) {
        if (x != this.lastMouseX || y != this.lastMouseY || this.ui.getLastHoveredElement() != this.ui.getLastMouseMoveElement()) {
            this.lastMouseX = x;
            this.lastMouseY = y;
            this.widget.mouseMoved(x, y);
        }
    }

    @Nullable ModularUIWidget keyboardListener() {
        return this.ui.getFocusedElement() == null ? null : this.widget;
    }

    void clearKeyboardFocus() {
        this.ui.clearFocus();
    }

    void cancelInput() {
        this.updateHover(0, 0, this.lastMouseX, this.lastMouseY, false);
        if (this.pressed != null) {
            this.widget.mouseReleased(this.pressed);
            this.pressed = null;
        }
        this.clearKeyboardFocus();
    }

    void remove() {
        this.cancelInput();
        this.ui.onRemoved();
    }
}
