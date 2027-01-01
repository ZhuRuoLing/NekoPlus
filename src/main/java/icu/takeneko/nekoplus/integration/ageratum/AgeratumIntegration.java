package icu.takeneko.nekoplus.integration.ageratum;

import dev.anvilcraft.lib.v2.integration.Integration;
import dev.anvilcraft.lib.v2.integration.IntegrationHook;
import dev.anvilcraft.lib.v2.integration.IntegrationType;
import dev.anvilcraft.lib.v2.rendering.preview.ViewportCameraRig;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionComponentFactory;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionContext;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.extend.MDNBTStructureComponent;
import dev.anvilcraft.resource.ageratum.client.registries.AgeratumRegistries;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.integration.ageratum.component.MDHugeItemComponent;
import icu.takeneko.nekoplus.integration.ageratum.component.MDInteractiveContentComponent;
import icu.takeneko.nekoplus.mixin.ageratum.MDNBTStructureComponentAccessor;
import net.neoforged.neoforge.registries.DeferredRegister;

@Integration(value = "ageratum", type = IntegrationType.CLIENT)
public final class AgeratumIntegration {
    private static final DeferredRegister<MDExtensionComponentFactory> MDEX_DR = DeferredRegister.create(
        AgeratumRegistries.EXTENSION_COMPONENT_FACTORY_REGISTRY_KEY,
        NekoPlus.MODID
    );

    static {
        MDEX_DR.register("huge_item", () -> MDHugeItemComponent::parse);
        MDEX_DR.register("ld_interactive_content", () -> MDInteractiveContentComponent::parse);
        MDEX_DR.register("structure", () -> AgeratumIntegration::parseStructure);
    }

    private static MDComponent parseStructure(MDExtensionContext context) {
        MDComponent component = MDNBTStructureComponent.parse(context);
        if (component instanceof MDNBTStructureComponentAccessor accessor) {
            ViewportCameraRig camera = accessor.nekoPlus$getCameraRig();
            camera.setRotationY(angle(context, "yaw", camera.getRotationY()));
            camera.setRotationX(Math.clamp(angle(context, "pitch", camera.getRotationX()), -89.9f, 89.9f));
        }
        return component;
    }

    private static float angle(MDExtensionContext context, String key, float fallback) {
        String value = context.params().get(key);
        if (value == null) {
            return fallback;
        }
        try {
            float degrees = Float.parseFloat(value);
            return Float.isFinite(degrees) ? degrees : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @SuppressWarnings("unused")
    public void applyClient() {
        MDEX_DR.register(IntegrationHook.getModEventBus());
    }
}
