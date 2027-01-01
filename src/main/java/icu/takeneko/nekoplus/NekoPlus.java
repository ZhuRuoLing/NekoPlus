package icu.takeneko.nekoplus;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.lib.v2.integration.IntegrationManager;
import dev.anvilcraft.lib.v2.registrum.Registrum;
import icu.takeneko.nekoplus.all.NPBlockEntities;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.all.NPCreativeTabs;
import icu.takeneko.nekoplus.all.NPDataComponents;
import icu.takeneko.nekoplus.all.NPEnhancementModules;
import icu.takeneko.nekoplus.all.NPItems;
import icu.takeneko.nekoplus.all.NPRecipeTypes;
import icu.takeneko.nekoplus.all.NPSoundEvents;
import icu.takeneko.nekoplus.all.NPStructurePieces;
import icu.takeneko.nekoplus.all.NPStructureTypes;
import icu.takeneko.nekoplus.config.NPConfig;
import icu.takeneko.nekoplus.data.NPDataGen;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(NekoPlus.MODID)
public class NekoPlus {
    public static final String MODID = "nekoplus";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Registrum REGISTRUM = Registrum.create(MODID);
    public static final IntegrationManager INTEGRATION_MANAGER = new IntegrationManager(NekoPlus.MODID);

    public NekoPlus(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, NPConfig.SPEC);

        setupRegistration(modEventBus);
        NPDataGen.setupDataGeneration(REGISTRUM);
        LOGGER.info("Ciallo～(∠・ω< )⌒★");
    }

    private void setupRegistration(IEventBus modEventBus) {
        NPBlocks.setupRegistration();
        NPBlockEntities.setupRegistration();
        NPItems.setupRegistration();
        NPCreativeTabs.DR.register(modEventBus);
        NPDataComponents.DR.register(modEventBus);
        NPSoundEvents.DR.register(modEventBus);
        NPRecipeTypes.DR.register(modEventBus);
        NPRecipeTypes.RECIPE_SERIALIZER_DR.register(modEventBus);
        NPEnhancementModules.DR.register(modEventBus);
        NPStructureTypes.DR.register(modEventBus);
        NPStructurePieces.DR.register(modEventBus);
        INTEGRATION_MANAGER.compileContent();
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static ModelResourceLocation modelLocation(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(MODID, path));
    }
}
