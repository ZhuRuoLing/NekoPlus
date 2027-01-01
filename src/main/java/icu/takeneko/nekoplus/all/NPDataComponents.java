package icu.takeneko.nekoplus.all;

import icu.takeneko.nekoplus.NekoPlus;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NPDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DR = DeferredRegister.create(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        NekoPlus.MODID
    );
}
