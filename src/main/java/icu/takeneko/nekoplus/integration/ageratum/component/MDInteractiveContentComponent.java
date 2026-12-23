package icu.takeneko.nekoplus.integration.ageratum.component;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDRenderContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.integration.ageratum.interactive.GuideInteractiveContent;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentBehavior;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentWidget;
import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.annotation.ParametersAreNonnullByDefault;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Optional;

@ParametersAreNonnullByDefault
public class MDInteractiveContentComponent extends MDComponent {
    private final Identifier sourceLocation;
    private final String behaviorClassName;
    private final MethodHandle behaviorConstructor;
    @Nullable
    private final Document document;

    private MDInteractiveContentComponent(
        Identifier sourceLocation,
        String behaviorClassName,
        MethodHandle behaviorConstructor,
        @Nullable Document document
    ) {
        super(FormattedText.EMPTY);
        this.sourceLocation = sourceLocation;
        this.behaviorClassName = behaviorClassName;
        this.behaviorConstructor = behaviorConstructor;
        this.document = document;
    }

    @Override
    public int getPreferredWidth(Minecraft minecraft, int maxX, int maxY) {
        InteractiveContentWidget widget = this.layout(maxX, maxY);
        return widget == null ? 0 : widget.width();
    }

    @Override
    public int getHeight(Minecraft minecraft, int maxX, int maxY) {
        InteractiveContentWidget widget = this.layout(maxX, maxY);
        return widget == null ? 0 : widget.height();
    }

    @Override
    public void extractRenderState(MDRenderContext context) {
        InteractiveContentWidget widget = this.layout(context.maxX(), context.maxY());
        if (widget != null) widget.extractRenderState(context);
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, double x, double y, int button, int maxX) {
        GuideInteractiveContent.Scope scope = GuideInteractiveContent.current();
        if (scope == null || scope.pointer() == null) return false;
        InteractiveContentWidget widget = scope.widget(this);
        MouseButtonEvent event = scope.pointer().buttonEvent();
        if (widget == null || event == null) return false;
        boolean consumed = widget.mouseClicked(x, y, event, scope.pointer().doubleClick());
        scope.host().claimKeyboardFocus(widget);
        return consumed;
    }

    @Override
    public boolean mouseDragged(Minecraft minecraft, double x, double y, int button, double dragX, double dragY, int maxX) {
        GuideInteractiveContent.Scope scope = GuideInteractiveContent.current();
        if (scope == null || scope.pointer() == null) return false;
        InteractiveContentWidget widget = scope.widget(this);
        GuideInteractiveContent.Pointer pointer = scope.pointer();
        MouseButtonEvent event = pointer.buttonEvent();
        return widget != null && event != null && widget.mouseDragged(
            x, y, event, dragX / pointer.guideScale(), dragY / pointer.guideScale(), pointer.overContent()
        );
    }

    @Override
    public boolean mouseReleased(Minecraft minecraft, double x, double y, int button, int maxX) {
        GuideInteractiveContent.Scope scope = GuideInteractiveContent.current();
        if (scope == null || scope.pointer() == null) return false;
        InteractiveContentWidget widget = scope.widget(this);
        GuideInteractiveContent.Pointer pointer = scope.pointer();
        MouseButtonEvent event = pointer.buttonEvent();
        return widget != null && event != null && widget.mouseReleased(x, y, event, pointer.overContent());
    }

    @Override
    public boolean mouseScrolled(Minecraft minecraft, double x, double y, double scrollY, int maxX) {
        GuideInteractiveContent.Scope scope = GuideInteractiveContent.current();
        if (scope == null || scope.pointer() == null) return false;
        InteractiveContentWidget widget = scope.widget(this);
        GuideInteractiveContent.Pointer pointer = scope.pointer();
        return widget != null && pointer.overContent() && widget.mouseScrolled(x, y, pointer.x(), pointer.y(), scrollY);
    }

    private @Nullable InteractiveContentWidget layout(int maxX, int maxY) {
        GuideInteractiveContent.Scope scope = GuideInteractiveContent.current();
        return scope == null ? null : scope.layout(this, maxX, maxY);
    }

    public Optional<UI> mountUi() {
        try {
            InteractiveContentBehavior behavior = (InteractiveContentBehavior) this.behaviorConstructor.invokeExact();
            return Optional.of(UI.of(behavior, behavior.mountDocument(this.document)));
        } catch (Throwable exception) {
            NekoPlus.LOGGER.warn(
                "Failed to mount interactive content in {} (behavior={})",
                this.sourceLocation,
                this.behaviorClassName,
                exception
            );
            return Optional.empty();
        }
    }

    private static @Nullable Document loadDocument(String xmlContent, @Nullable String include)
        throws IOException, ParserConfigurationException, SAXException {
        if (include != null) {
            Identifier location = Identifier.tryParse(include);
            if (location == null || location.getPath().isEmpty()) {
                throw new IllegalArgumentException("Invalid interactive XML resource ID: " + include);
            }
            try (InputStream input = Minecraft.getInstance().getResourceManager().open(location)) {
                return parseDocument(new InputSource(input));
            }
        }
        if (xmlContent.isBlank()) {
            return null;
        }
        return parseDocument(new InputSource(new StringReader(xmlContent)));
    }

    private static Document parseDocument(InputSource source) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler());
        Document document = builder.parse(source);
        if (!document.getDocumentElement().getTagName().equals("ldlib2-ui")) {
            throw new SAXException("Expected an <ldlib2-ui> document root");
        }
        return document;
    }

    private static MethodHandle resolveBehaviorConstructor(String className) throws ReflectiveOperationException {
        Class<? extends InteractiveContentBehavior> type = Class.forName(
            className,
            false,
            InteractiveContentBehavior.class.getClassLoader()
        ).asSubclass(InteractiveContentBehavior.class);

        return MethodHandles.lookup()
            .unreflectConstructor(type.getConstructor())
            .asType(MethodType.methodType(InteractiveContentBehavior.class));
    }

    @SneakyThrows
    public static MDComponent parse(MDExtensionContext context) {
        String behaviorClassName = context.params().getOrDefault("behavior", "");
        String include = context.params().get("include");
        return new MDInteractiveContentComponent(
            context.sourceLocation(),
            behaviorClassName,
            resolveBehaviorConstructor(behaviorClassName),
            loadDocument(context.rawContent(), include)
        );
    }
}
