package icu.takeneko.nekoplus.gametest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLLoader;

public final class NPGameTests {
    private NPGameTests() {
    }

    public static void setupRegistration(IEventBus eventBus, String modId) {
        if (FMLLoader.getCurrent().isProduction()) return;
        NetworkingPoleGameTest.register(eventBus, modId);
    }
}
