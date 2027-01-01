package icu.takeneko.nekoplus.all;

import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.foundation.item.module.type.NPEnhancementModuleType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@EventBusSubscriber(modid = NekoPlus.MODID)
public class NPRegistries {
    public static final ResourceKey<Registry<NPEnhancementModuleType<?>>> ENHANCEMENT_MODULE_TYPE_KEY =
        ResourceKey.createRegistryKey(NekoPlus.location("enhancement_module_type"));

    private static @Nullable Registry<NPEnhancementModuleType<?>> enhancementModuleType;

    @SubscribeEvent
    public static void on(NewRegistryEvent event) {
        enhancementModuleType = event.create(
            new RegistryBuilder<>(ENHANCEMENT_MODULE_TYPE_KEY)
                .maxId(512)
                .sync(true)
        );
    }

    public static Registry<NPEnhancementModuleType<?>> getEnhancementModuleTypeRegistry() {
        return Objects.requireNonNull(
            enhancementModuleType,
            "Enhancement module type registry has not been initialized yet"
        );
    }
}
