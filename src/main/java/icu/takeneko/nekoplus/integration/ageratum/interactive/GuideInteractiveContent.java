package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUIWidget;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import icu.takeneko.nekoplus.integration.ageratum.component.MDInteractiveContentComponent;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public final class GuideInteractiveContent {
    private static final ScopedValue<Scope> ACTIVE = ScopedValue.newInstance();

    private final Map<MDInteractiveContentComponent, Optional<InteractiveContentWidget>> widgets = new IdentityHashMap<>();
    private @Nullable InteractiveContentWidget keyboardFocus;

    public boolean updateKeyboardFocus(BooleanSupplier click) {
        InteractiveContentWidget previous = this.keyboardFocus;
        this.keyboardFocus = null;
        try {
            return click.getAsBoolean();
        } finally {
            if (previous != null && previous != this.keyboardFocus) previous.clearKeyboardFocus();
        }
    }

    public void claimKeyboardFocus(InteractiveContentWidget widget) {
        if (widget.keyboardListener() != null) this.keyboardFocus = widget;
    }

    public @Nullable ModularUIWidget keyboardListener() {
        return this.keyboardFocus == null ? null : this.keyboardFocus.keyboardListener();
    }

    public void clearKeyboardFocus() {
        InteractiveContentWidget previous = this.keyboardFocus;
        this.keyboardFocus = null;
        if (previous != null) previous.clearKeyboardFocus();
    }

    public ScopedValue.Carrier bind(int viewportHeight, @Nullable Pointer pointer) {
        return ScopedValue.where(ACTIVE, new Scope(this, viewportHeight, pointer));
    }

    public static @Nullable Scope current() {
        return ACTIVE.isBound() ? ACTIVE.get() : null;
    }

    public void rebuild(List<MDComponent> components) {
        this.keyboardFocus = null;
        this.widgets.entrySet().removeIf(entry -> {
            if (components.stream().anyMatch(component -> component == entry.getKey())) {
                entry.getValue().ifPresent(InteractiveContentWidget::cancelInput);
                return false;
            }
            entry.getValue().ifPresent(InteractiveContentWidget::remove);
            return true;
        });
    }

    public void remove() {
        this.keyboardFocus = null;
        this.widgets.values().forEach(widget -> widget.ifPresent(InteractiveContentWidget::remove));
        this.widgets.clear();
    }

    public record Scope(GuideInteractiveContent host, int viewportHeight, @Nullable Pointer pointer) {
        public @Nullable InteractiveContentWidget layout(MDInteractiveContentComponent component, int maxX, int maxY) {
            if (maxX <= 0 || maxY <= 0) return null;
            InteractiveContentWidget widget = this.host.widgets.computeIfAbsent(
                component, key -> key.mountUi().map(InteractiveContentWidget::new)
            ).orElse(null);
            if (widget != null) {
                widget.layout(maxX, Math.min(maxY, Math.max(1, this.viewportHeight)));
            }
            return widget;
        }

        public @Nullable InteractiveContentWidget widget(MDInteractiveContentComponent component) {
            return this.host.widgets.getOrDefault(component, Optional.empty()).orElse(null);
        }
    }

    public record Pointer(
        double x,
        double y,
        double guideScale,
        boolean overContent,
        @Nullable MouseButtonEvent buttonEvent,
        boolean doubleClick
    ) {}
}
