package icu.takeneko.nekoplus.client;

import com.lowdragmc.lowdraglib2.editor.resource.EditorResourceEvent;
import com.lowdragmc.lowdraglib2.editor.resource.ResourceInstance;
import com.lowdragmc.lowdraglib2.editor.resource.TexturesResource;
import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import dev.anvilcraft.lib.v2.cube.client.CubeSelection;
import dev.anvilcraft.lib.v2.integration.IntegrationHook;
import dev.dubhe.anvilcraft.api.rendering.CacheableBlockEntityRenderers;
import dev.dubhe.anvilcraft.client.renderer.laser.LaserRenderer;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPBlockEntities;
import icu.takeneko.nekoplus.all.NPHammerTooltipProviders;
import icu.takeneko.nekoplus.client.renderer.animation.NPMolangValues;
import icu.takeneko.nekoplus.ui.NPGuiResources;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = NekoPlus.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = NekoPlus.MODID, value = Dist.CLIENT)
public class NekoPlusClient {

    public NekoPlusClient(ModContainer container, IEventBus modEventBus) {
        IntegrationHook.setModEventBus(modEventBus);
        IntegrationHook.setModContainer(container);
        NekoPlus.INTEGRATION_MANAGER.loadAllClientIntegrations();

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NPHammerTooltipProviders.setupRegistration();

        CubeSelection.enableNamespace(NekoPlus.MODID);
        CubeSelection.registerOutlineExclusion(
            NekoPlus.location("combined_outline"),
            state -> NekoPlus.MODID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())
        );
    }

    @SubscribeEvent
    public static void on(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CacheableBlockEntityRenderers.register(
                NPBlockEntities.HIGH_ENERGY_LASER.get(),
                new LaserRenderer()
            );
            NPMolangValues.register();
        });
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void on(EditorResourceEvent.LoadBuiltin event) {
        if (event.resourceInstance.resource == TexturesResource.INSTANCE) {
            NPGuiResources.setupRegistration((ResourceInstance<IGuiTexture>) event.resourceInstance);
        }
    }
}
