package icu.takeneko.nekoplus.data;

import dev.anvilcraft.lib.v2.registrum.Registrum;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import icu.takeneko.nekoplus.data.provider.NPLootTablesProvider;
import icu.takeneko.nekoplus.data.provider.NPTagsGen;
import icu.takeneko.nekoplus.data.provider.NPRecipesGen;
import icu.takeneko.nekoplus.data.provider.NPSounds;
import icu.takeneko.nekoplus.data.provider.NPTranslations;
import icu.takeneko.nekoplus.data.provider.NPVillagerTrades;
import icu.takeneko.nekoplus.data.provider.NPWorldGen;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber
public class NPDataGen {
    public static void setupDataGeneration(Registrum registrum) {
        registrum.addDataGenerator(ProviderType.BLOCK_TAGS, NPTagsGen::setupBlockTags);
        registrum.addDataGenerator(ProviderType.ITEM_TAGS, NPTagsGen::setupItemTags);
        registrum.addDataGenerator(ProviderType.LANG, NPTranslations::addTranslations);
        registrum.addDataGenerator(ProviderType.RECIPE, NPRecipesGen::addRecipes);
    }

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.BLOCK_SOUND_SET, NPSounds::bootstrapBlockSoundSets)
            .add(Registries.VILLAGER_TRADE, NPVillagerTrades::bootstrap)
            .add(Registries.STRUCTURE, NPWorldGen::bootstrapStructures)
            .add(Registries.STRUCTURE_SET, NPWorldGen::bootstrapStructureSets);
    }

    @SubscribeEvent
    public static void on(GatherDataEvent.Client event) {
        event.addProvider(NPSounds::new);
        event.addProvider(NPLootTablesProvider::new);
        event.addProvider(NPTagsGen.BiomesProvider::new);
        event.addProvider(NPTagsGen.VillagerTradesProvider::new);
    }
}
