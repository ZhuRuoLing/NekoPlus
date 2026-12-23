package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import dev.vfyjxf.taffy.style.FlexDirection;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class InteractiveContentBehavior extends UIElement {

    protected InteractiveContentBehavior() {
        addClass("np-ui-container");
    }

    public abstract void onMount();

    public List<Stylesheet> mountDocument(@Nullable Document xml) {
        if (xml == null) {
            this.onMount();
            return List.of();
        }
        Element rootElement = xml.getDocumentElement();
        NodeList nodes = rootElement.getChildNodes();
        List<Stylesheet> stylesheets = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && node instanceof Element element) {
                String tagName = element.getTagName();
                switch (tagName) {
                    case "root" -> this.loadXml(element);
                    case "style" -> {
                        String content = element.getTextContent();
                        if (content != null && !content.isBlank()) {
                            stylesheets.add(Stylesheet.parse(content));
                        }
                    }
                    case "stylesheet" -> {
                        String location = XmlUtils.getAsString(element, "location", "");
                        if (!location.isEmpty()) {
                            Identifier rs = Identifier.tryParse(location);
                            if (rs != null) {
                                Stylesheet stylesheet = StylesheetManager.INSTANCE.getStylesheet(rs);
                                if (stylesheet != null) {
                                    stylesheets.add(stylesheet);
                                }
                            }
                        }
                    }
                }
            }
        }
        this.onMount();
        return stylesheets;
    }

    protected <T> Optional<T> selectElement(String id, Class<T> type) {
        return this.selectId(id, type).findFirst();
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
}
