package icu.takeneko.nekoplus.integration.ageratum;

import dev.anvilcraft.lib.v2.integration.Integration;
import dev.anvilcraft.lib.v2.integration.IntegrationHook;
import dev.anvilcraft.lib.v2.integration.IntegrationType;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.MDExtensionComponentFactory;
import dev.anvilcraft.resource.ageratum.client.registries.AgeratumRegistries;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.integration.ageratum.component.MDHugeItemComponent;
import icu.takeneko.nekoplus.integration.ageratum.component.MDInteractiveContentComponent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Integration(value = "ageratum", type = IntegrationType.CLIENT)
public final class AgeratumIntegration {
    private static final DeferredRegister<MDExtensionComponentFactory> MDEX_DR = DeferredRegister.create(AgeratumRegistries.EXTENSION_COMPONENT_FACTORY_REGISTRY_KEY, NekoPlus.MODID);

    static {
        MDEX_DR.register("huge_item", () -> MDHugeItemComponent::parse);
        MDEX_DR.register("ld_interactive_content", () -> MDInteractiveContentComponent::parse);
    }

    @SuppressWarnings("unused")
    public void applyClient() {
        MDEX_DR.register(IntegrationHook.getModEventBus());
    }
}
