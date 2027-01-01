package icu.takeneko.nekoplus.integration.ageratum.component;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponentHost;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDInteractiveComponent;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentBehavior;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentWidget;
import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.ByteBuffer;

@NullMarked
public class MDInteractiveContentComponent extends MDComponent {
    private final ResourceLocation sourceLocation;
    private final String behaviorClassName;
    private final MethodHandle behaviorConstructor;
    private final @Nullable Document document;
    private final byte @Nullable [] includedXml;

    private MDInteractiveContentComponent(MDExtensionContext context)
        throws ReflectiveOperationException, IOException, ParserConfigurationException, SAXException {
        super(FormattedText.EMPTY);
        this.sourceLocation = context.sourceLocation();
        this.behaviorClassName = context.params().getOrDefault("behavior", "");
        this.behaviorConstructor = resolveBehaviorConstructor(this.behaviorClassName);
        String include = context.params().get("include");
        if (include != null) {
            ResourceLocation location = ResourceLocation.tryParse(include);
            if (location == null || location.getPath().isEmpty()) {
                throw new IllegalArgumentException("Invalid interactive XML resource ID: " + include);
            }
            try (InputStream input = Minecraft.getInstance().getResourceManager().open(location)) {
                this.includedXml = input.readAllBytes();
            }
            this.document = parseDocument(new InputSource(new ByteArrayInputStream(this.includedXml)));
        } else {
            this.includedXml = null;
            String xml = context.rawContent();
            this.document = xml.isBlank() ? null : parseDocument(new InputSource(new StringReader(xml)));
        }
    }

    @Override
    public @Nullable ByteBuffer interactiveContentRevision() {
        return this.includedXml == null ? null : ByteBuffer.wrap(this.includedXml).asReadOnlyBuffer();
    }

    @Override
    public @Nullable MDInteractiveComponent createInteractiveComponent(MDComponentHost host) {
        try {
            InteractiveContentBehavior behavior = (InteractiveContentBehavior) this.behaviorConstructor.invokeExact();
            return new InteractiveContentWidget(host, UI.of(behavior, behavior.mountDocument(this.document)));
        } catch (Throwable exception) {
            NekoPlus.LOGGER.warn(
                "Failed to mount interactive content in {} (behavior={})",
                this.sourceLocation,
                this.behaviorClassName,
                exception
            );
            return null;
        }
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
        return new MDInteractiveContentComponent(context);
    }
}
