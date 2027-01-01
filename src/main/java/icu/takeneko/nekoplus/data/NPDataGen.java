package icu.takeneko.nekoplus.data;

import dev.anvilcraft.lib.v2.registrum.Registrum;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.data.provider.NPLootTablesProvider;
import icu.takeneko.nekoplus.data.provider.NPRecipesGen;
import icu.takeneko.nekoplus.data.provider.NPSounds;
import icu.takeneko.nekoplus.data.provider.NPTagsGen;
import icu.takeneko.nekoplus.data.provider.NPTranslations;
import icu.takeneko.nekoplus.data.provider.NPWorldGen;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = NekoPlus.MODID)
public class NPDataGen {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
        .add(Registries.STRUCTURE, NPWorldGen::bootstrapStructures)
        .add(Registries.STRUCTURE_SET, NPWorldGen::bootstrapStructureSets);

    public static void setupDataGeneration(Registrum registrum) {
        registrum.addDataGenerator(ProviderType.BLOCK_TAGS, NPTagsGen::setupBlockTags);
        registrum.addDataGenerator(ProviderType.LANG, NPTranslations::addTranslations);
        registrum.addDataGenerator(ProviderType.RECIPE, NPRecipesGen::addRecipes);
    }

    @SubscribeEvent
    public static void on(GatherDataEvent event) {
        event.createProvider(output -> new NPSounds(output, event.getExistingFileHelper()));
        event.createDatapackRegistryObjects(BUILDER);
        event.createProvider(NPLootTablesProvider::new);
        event.createProvider((output, lookupProvider) -> new NPTagsGen.BiomesProvider(
            output,
            lookupProvider,
            event.getExistingFileHelper()
        ));
    }
}
