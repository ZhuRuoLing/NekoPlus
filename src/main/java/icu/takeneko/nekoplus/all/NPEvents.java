package icu.takeneko.nekoplus.all;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.foundation.Tickable;
import icu.takeneko.nekoplus.foundation.item.module.NPEnhancementModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.List;

public class NPEvents {
    @EventBusSubscriber(modid = NekoPlus.MODID)
    public static class ModBus {
        @SubscribeEvent
        public static void on(RegisterCapabilitiesEvent event) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                NPBlockEntities.PARTICLE_STABILIZER.get(),
                (a, v) -> {
                    if (v == null) return a.getItemHandler();
                    if (v == Direction.DOWN) return a.getItemHandler().slice(2, 6, false);
                    return a.getItemHandler().slice(0, 2, true);
                }
            );
        }

        @SubscribeEvent
        public static void on(FMLCommonSetupEvent event) {
            event.enqueueWork(NPItemTooltips::setupTooltips);
        }
    }

    @EventBusSubscriber(modid = NekoPlus.MODID)
    public static class GameBus {
        @SubscribeEvent
        public static void on(ItemAttributeModifierEvent event) {
            ItemStack itemStack = event.getItemStack();
            List<NPEnhancementModule> list = itemStack.get(NPDataComponents.ENHANCEMENT_MODULE);
            if (list == null || list.isEmpty()) return;
            for (NPEnhancementModule module : list) {
                module.applyAttributeModifier(event);
            }
        }

        @SubscribeEvent
        public static void on(PlayerEvent.BreakSpeed event) {
            Player player = event.getEntity();
            if (!player.onGround() && event.getOriginalSpeed() < event.getOriginalSpeed() * 5) {
                ItemStack item = player.getItemBySlot(EquipmentSlot.CHEST);
                List<NPEnhancementModule> list = item.get(NPDataComponents.ENHANCEMENT_MODULE);
                if (list == null) return;
                for (NPEnhancementModule module : list) {
                    if (module.getType() == NPEnhancementModules.ANTI_GRAVITY.get()) {
                        event.setNewSpeed(event.getNewSpeed() * 5);
                    }
                }
            }
        }
    }

    @EventBusSubscriber(modid = NekoPlus.MODID, value = Dist.CLIENT)
    public static class Client {
        @SubscribeEvent
        public static void on(ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            if (!(mc.screen instanceof ModularUIScreen screen)) return;
            UIElement mainGroup = screen.modularUI.ui.rootElement;
            if (mainGroup instanceof Tickable tickable) {
                tickable.tick();
            }
        }
    }
}
