package icu.takeneko.nekoplus.event;

import dev.dubhe.anvilcraft.api.event.AnvilBehaviorRegisterEvent;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import dev.dubhe.anvilcraft.api.event.LightningBoltStrikeEvent;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.all.NPBlocks;
import icu.takeneko.nekoplus.anvil.UpgradeToGenericNetworkingPoleBehavior;
import icu.takeneko.nekoplus.block.HugeBatteryBlock;
import icu.takeneko.nekoplus.block.ParticleStabilizerBlock;
import icu.takeneko.nekoplus.block.tile.BatteryBlockEntity;
import icu.takeneko.nekoplus.block.tile.BlastCrystalBlockEntity;
import icu.takeneko.nekoplus.block.tile.ParticleStabilizerBlockEntity;
import icu.takeneko.nekoplus.config.NPConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;

public final class NPGameplayEvents {
    private NPGameplayEvents() {
    }

    @EventBusSubscriber(modid = NekoPlus.MODID)
    public static final class GameBus {
        private GameBus() {
        }

        @SubscribeEvent
        public static void onLightningStrike(LightningBoltStrikeEvent event) {
            BlockPos pos = event.getPos();
            Level level = event.getLevel();
            BlockState blockState = level.getBlockState(pos);
            BlockEntity be = null;
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (belowState.is(NPBlocks.BATTERY)) {
                be = level.getBlockEntity(below);
            } else if (belowState.is(NPBlocks.HUGE_BATTERY)) {
                be = level.getBlockEntity(((HugeBatteryBlock) belowState.getBlock()).getMainPartPos(below, belowState));
            }
            if (blockState.getBlock() instanceof LightningRodBlock && be instanceof BatteryBlockEntity battery) {
                int charged = Mth.floor(NPConfig.BATTERY_CAPACITY.getAsLong() * 0.5f);
                battery.chargeDirect(charged);
            }
        }

        @SubscribeEvent
        public static void onAnvilBehaviorRegister(AnvilBehaviorRegisterEvent event) {
            event.registerBehavior(UpgradeToGenericNetworkingPoleBehavior::matches, new UpgradeToGenericNetworkingPoleBehavior());
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onAnvilCollisionBlock(AnvilEvent.CollisionBlock event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;
            BlockPos pos = event.getPos();
            if (!(level.getBlockState(pos).getBlock() instanceof ParticleStabilizerBlock)) return;
            if (!(level.getBlockEntity(pos) instanceof ParticleStabilizerBlockEntity blockEntity)) return;
            if (blockEntity.handleCollision(event)) {
                event.setCanceled(true);
            }
        }
    }

    @EventBusSubscriber(modid = NekoPlus.MODID)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void onConfigLoading(ModConfigEvent.Loading event) {
            reloadConfigAccess(event);
        }

        @SubscribeEvent
        public static void onConfigReloading(ModConfigEvent.Reloading event) {
            reloadConfigAccess(event);
        }

        private static void reloadConfigAccess(ModConfigEvent event) {
            if (event.getConfig().getSpec() == NPConfig.SPEC) {
                BlastCrystalBlockEntity.config().reload();
            }
        }
    }
}
