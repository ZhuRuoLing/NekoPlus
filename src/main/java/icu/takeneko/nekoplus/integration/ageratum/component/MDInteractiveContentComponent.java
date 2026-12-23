package icu.takeneko.nekoplus.integration.ageratum.component;

import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class MDInteractiveContentComponent extends MDComponent {
    private final String behaviorClassName;
    private final String xmlContent;
    @Nullable
    private final Identifier includeXmlLocation;

    public MDInteractiveContentComponent(
        String behaviorClassName,
        String xmlContent,
        @Nullable Identifier includeXmlLocation
    ) {
        super(FormattedText.EMPTY);
        this.behaviorClassName = behaviorClassName;
        this.xmlContent = xmlContent;
        this.includeXmlLocation = includeXmlLocation;
    }

    public static MDComponent parse(MDExtensionContext context) {
        String behaviorClassName = context.params().getOrDefault("behavior", "");
        String includeXmlPathString = context.params().getOrDefault("include", null);
        Identifier includeXmlLocation = null;
        if (includeXmlPathString != null) {
            includeXmlLocation = Identifier.tryParse(includeXmlPathString);
        }
        String xmlContent = context.rawContent();
        return new MDInteractiveContentComponent(behaviorClassName, xmlContent, includeXmlLocation);
    }
}
