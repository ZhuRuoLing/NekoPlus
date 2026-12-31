package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUIClientAccess;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUIWidget;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDRenderContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponentHost;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponentHost.ScreenPoint;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDInteractiveComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class InteractiveContentWidget implements MDInteractiveComponent {
    private final MDComponentHost host;
    private final ModularUI ui;
    private final ModularUIWidget widget;
    private float measuredWidth;
    private float measuredHeight;
    private int width;
    private int height;
    private float scale = 1;
    private double lastMouseX = Double.NaN;
    private double lastMouseY = Double.NaN;
    private @Nullable MouseButtonEvent pressed;

    public InteractiveContentWidget(MDComponentHost host, UI content) {
        this.host = host;
        this.ui = new ModularUI(content);
        this.ui.setTickWhileRending(false);
        this.ui.setAllowDebugMode(false);
        this.widget = ModularUIClientAccess.getWidget(this.ui);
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int localMouseX, int localMouseY, float ignoredPartialTick) {
        if (this.width <= 0 || this.height <= 0) return;
        MDRenderContext context = this.host.renderContext();
        ScreenPoint point = this.host.toScreen(context.mouseX(), context.mouseY());
        int mouseX = (int) Math.round(point.x());
        int mouseY = (int) Math.round(point.y());
        float partialTick = context.minecraft().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        GUIContext clipContext = GUIContext.of(graphics, mouseX, mouseY, partialTick);
        clipContext.enableScissor(0, 0, this.width, this.height);
        try {
            ScreenRectangle clip = clipContext.peekScissor();
            if (clip != null && (clip.width() == 0 || clip.height() == 0)) {
                this.clearHover();
                return;
            }
            boolean hovered = this.isMouseOver(context.mouseX(), context.mouseY()) && graphics.containsPointInScissor(mouseX, mouseY);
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.pressed != null || !this.isMouseOver(event.x(), event.y())) return false;
        MouseButtonEvent screenEvent = this.screenEvent(event);
        boolean consumed = this.widget.mouseClicked(screenEvent, doubleClick);
        if (consumed) this.pressed = screenEvent;
        if (!consumed && this.shouldTakeFocusAfterInteraction()) this.host.requestFocus();
        return consumed;
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return this.ui.getFocusedElement() != null;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.pressed == null || this.pressed.button() != event.button()) return false;
        MouseButtonEvent current = this.screenEvent(event);
        ScreenPoint previous = this.host.toScreen(event.x() - dragX, event.y() - dragY);
        this.widget.mouseDragged(current, current.x() - previous.x(), current.y() - previous.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.pressed == null || this.pressed.button() != event.button()) return false;
        this.pressed = null;
        this.widget.mouseReleased(this.screenEvent(event));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!this.isMouseOver(x, y)) return false;
        ScreenPoint point = this.updatePointer(x, y);
        return this.widget.mouseScrolled(point.x(), point.y(), scrollX, scrollY);
    }

    private MouseButtonEvent screenEvent(MouseButtonEvent event) {
        ScreenPoint point = this.updatePointer(event.x(), event.y());
        return new MouseButtonEvent(point.x(), point.y(), event.buttonInfo());
    }

    private ScreenPoint updatePointer(double x, double y) {
        ScreenPoint point = this.host.toScreen(x, y);
        if (this.isMouseOver(x, y)) {
            this.ui.refreshHoveredElement(
                (float) (x / this.scale + this.ui.getLeftPos()), (float) (y / this.scale + this.ui.getTopPos())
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
        if (x != this.lastMouseX || y != this.lastMouseY || this.ui.getLastHoveredElement() != this.ui.getLastMouseMoveElement()) {
            this.lastMouseX = x;
            this.lastMouseY = y;
            this.widget.mouseMoved(x, y);
        }
    }

    @Override
    public void mouseCaptureLost() {
        MouseButtonEvent event = this.pressed;
        this.pressed = null;
        this.clearHover();
        if (event != null) this.widget.mouseReleased(event);
    }

    @Override
    public void setFocused(boolean focused) {
        this.widget.setFocused(focused);
        if (!focused) this.ui.clearFocus();
    }

    @Override
    public boolean isFocused() {
        return this.widget.isFocused();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return this.widget.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return this.widget.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return this.widget.charTyped(event);
    }

    @Override
    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        return this.widget.preeditUpdated(event);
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
}
