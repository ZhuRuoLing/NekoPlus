package icu.takeneko.nekoplus.integration.ageratum.interactive;

import com.lowdragmc.lowdraglib2.gui.ui.style.Stylesheet;
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import icu.takeneko.nekoplus.foundation.ui.UIRootContainer;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

public abstract class InteractiveContentBehavior extends UIRootContainer {

    protected InteractiveContentBehavior() {
        super();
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
                            ResourceLocation rs = ResourceLocation.tryParse(location);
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
}
