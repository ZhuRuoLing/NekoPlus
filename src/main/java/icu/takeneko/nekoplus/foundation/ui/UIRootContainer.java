package icu.takeneko.nekoplus.foundation.ui;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import dev.vfyjxf.taffy.style.FlexDirection;
import net.minecraft.network.chat.Component;

import java.util.Optional;

public class UIRootContainer extends UIElement {

    public UIRootContainer() {
        addClass("np-ui-root-container");
    }

    public static TextElement translatableText(String key, Object... args) {
        return new TextElement().setText(Component.translatable(key, args));
    }

    public static UIElement div(
        UIElement... children
    ) {
        UIElement e = new UIElement();
        e.addChildren(children);
        return e;
    }

    public static UIElement column(
        UIElement... children
    ) {
        return div(children);
    }

    public static UIElement row(
        UIElement... children
    ) {
        return div(children).layout(l -> l.flexDirection(FlexDirection.ROW));
    }

    protected <T> Optional<T> selectElement(String id, Class<T> type) {
        return this.selectId(id, type).findFirst();
    }
}
