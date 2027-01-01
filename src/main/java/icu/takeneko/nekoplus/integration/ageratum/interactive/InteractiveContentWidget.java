package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import com.lowdragmc.lowdraglib2.math.Rect;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDRenderContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponentHost;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponentHost.ScreenPoint;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDInteractiveComponent;
import net.minecraft.client.gui.GuiGraphics;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class InteractiveContentWidget implements MDInteractiveComponent {
    private final MDComponentHost host;
    private final ModularUI ui;
    private final ModularUI.ModularUIWidget widget;
    private float measuredWidth;
    private float measuredHeight;
    private int width;
    private int height;
    private float scale = 1;
    private double lastMouseX = Double.NaN;
    private double lastMouseY = Double.NaN;
    private @Nullable PressedButton pressed;

    public InteractiveContentWidget(MDComponentHost host, UI content) {
        this.host = host;
        this.ui = new ModularUI(content);
        this.ui.setTickWhileRending(false);
        this.ui.setAllowDebugMode(false);
        this.widget = this.ui.getWidget();
    }

    @Override
    public void tick() {
        this.ui.tick();
    }

    @Override
    public int getPreferredWidth(int availableWidth, int viewportHeight) {
        this.ui.init(availableWidth, viewportHeight);
        this.measuredWidth = this.ui.ui.rootElement.getSizeWidth();
        this.measuredHeight = this.ui.ui.rootElement.getSizeHeight();
        this.width = Math.min(availableWidth, (int) Math.ceil(this.measuredWidth));
        return this.width;
    }

    @Override
    public int getHeight(int availableWidth, int viewportHeight) {
        this.scale = this.measuredWidth > availableWidth ? availableWidth / this.measuredWidth : 1;
        this.height = (int) Math.ceil(this.measuredHeight * this.scale);
        return this.height;
    }

    @Override
    public void render(GuiGraphics graphics, int localMouseX, int localMouseY, float ignoredPartialTick) {
        if (this.width <= 0 || this.height <= 0) {
            return;
        }
        MDRenderContext context = this.host.renderContext();
        ScreenPoint point = this.host.toScreen(context.mouseX(), context.mouseY());
        int mouseX = (int) Math.round(point.x());
        int mouseY = (int) Math.round(point.y());
        float partialTick = context.minecraft().getTimer().getGameTimeDeltaPartialTick(false);
        GUIContext clipContext = GUIContext.of(this.ui, graphics, mouseX, mouseY, partialTick);
        clipContext.enableScissor(0, 0, this.width, this.height);
        try {
            Rect clip = clipContext.scissorStack.isEmpty() ? null : clipContext.scissorStack.top();
            if (clip != null && (clip.getWidth() == 0 || clip.getHeight() == 0)) {
                this.clearHover();
                return;
            }
            boolean hovered = this.isMouseOver(context.mouseX(), context.mouseY())
                && graphics.containsPointInScissor(mouseX, mouseY);
            PoseStack pose = graphics.pose();
            pose.pushPose();
            try {
                pose.scale(this.scale, this.scale, 1f);
                pose.translate(-this.ui.getLeftPos(), -this.ui.getTopPos(), 0f);
                if (!pose.last().pose().equals(this.ui.getLastDrawPose(), 0f)) {
                    this.ui.ui.rootElement.clearPoseCache();
                }
                if (hovered) {
                    this.widget.render(graphics, mouseX, mouseY, partialTick);
                } else {
                    this.widget.render(graphics, Integer.MAX_VALUE, Integer.MAX_VALUE, partialTick);
                }
            } finally {
                pose.popPose();
            }
            if (this.measuredWidth != this.ui.ui.rootElement.getSizeWidth()
                || this.measuredHeight != this.ui.ui.rootElement.getSizeHeight()) {
                this.host.invalidateLayout();
            }
            this.dispatchMouseMove(mouseX, mouseY);
        } finally {
            clipContext.disableScissor();
        }
    }

    @Override
    public boolean isMouseOver(double x, double y) {
        return x >= 0 && y >= 0 && x < this.width && y < this.height && this.host.isInsideViewport(x, y);
    }

    @Override
    public void mouseMoved(double x, double y) {
        this.updatePointer(x, y);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (this.pressed != null || !this.isMouseOver(x, y)) {
            return false;
        }
        ScreenPoint point = this.updatePointer(x, y);
        boolean consumed = this.widget.mouseClicked(point.x(), point.y(), button);
        if (consumed) {
            this.pressed = new PressedButton(point.x(), point.y(), button);
        }
        if (!consumed && this.ui.getFocusedElement() != null) {
            this.host.requestFocus();
        }
        return consumed;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
        if (this.pressed == null || this.pressed.button() != button) {
            return false;
        }
        ScreenPoint current = this.updatePointer(x, y);
        ScreenPoint previous = this.host.toScreen(x - dragX, y - dragY);
        this.widget.mouseDragged(current.x(), current.y(), button, current.x() - previous.x(), current.y() - previous.y());
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (this.pressed == null || this.pressed.button() != button) {
            return false;
        }
        this.pressed = null;
        ScreenPoint point = this.updatePointer(x, y);
        this.widget.mouseReleased(point.x(), point.y(), button);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!this.isMouseOver(x, y)) {
            return false;
        }
        ScreenPoint point = this.updatePointer(x, y);
        return this.widget.mouseScrolled(point.x(), point.y(), scrollX, scrollY);
    }

    private ScreenPoint updatePointer(double x, double y) {
        ScreenPoint point = this.host.toScreen(x, y);
        if (this.isMouseOver(x, y)) {
            this.ui.refreshHoveredElement(
                (float) (x / this.scale + this.ui.getLeftPos()),
                (float) (y / this.scale + this.ui.getTopPos())
            );
        } else {
            this.ui.refreshHoveredElement(Float.MAX_VALUE, Float.MAX_VALUE);
        }
        this.dispatchMouseMove(point.x(), point.y());
        return point;
    }

    private void clearHover() {
        this.ui.refreshHoveredElement(Float.MAX_VALUE, Float.MAX_VALUE);
        this.dispatchMouseMove(this.lastMouseX, this.lastMouseY);
    }

    private void dispatchMouseMove(double x, double y) {
        if (x != this.lastMouseX
            || y != this.lastMouseY
            || this.ui.getLastHoveredElement() != this.ui.getLastMouseMoveElement()) {
            this.lastMouseX = x;
            this.lastMouseY = y;
            this.widget.mouseMoved(x, y);
        }
    }

    @Override
    public void mouseCaptureLost() {
        PressedButton active = this.pressed;
        this.pressed = null;
        this.clearHover();
        if (active != null) {
            this.widget.mouseReleased(active.x(), active.y(), active.button());
        }
    }

    @Override
    public void setFocused(boolean focused) {
        this.widget.setFocused(focused);
        if (!focused) {
            this.ui.clearFocus();
        }
    }

    @Override
    public boolean isFocused() {
        return this.widget.isFocused();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.widget.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return this.widget.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return this.widget.charTyped(codePoint, modifiers);
    }

    @Override
    public void removed() {
        try {
            this.mouseCaptureLost();
            this.ui.clearFocus();
        } finally {
            this.ui.onRemoved();
        }
    }

    private record PressedButton(double x, double y, int button) {
    }
}
