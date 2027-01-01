package icu.takeneko.nekoplus.event;

import dev.dubhe.anvilcraft.init.entity.ModVillagers;
import dev.dubhe.anvilcraft.init.item.ModItems;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.Optional;

@EventBusSubscriber(modid = NekoPlus.MODID)
public class NPVillagerTrades {
    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == ModVillagers.JEWELER.get()) {
            event.getTrades().get(2).add((trader, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 4),
                Optional.of(new ItemCost(ModItems.PROCESSOR.get(), 8)),
                new ItemStack(NPItems.MODULAR_ENHANCEMENT_TEMPLATE.get(), 4),
                16,
                10,
                0.5f
            ));
        }
    }
}
