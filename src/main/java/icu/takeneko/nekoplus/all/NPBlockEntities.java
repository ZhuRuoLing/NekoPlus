package icu.takeneko.nekoplus.all;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntityEntry;
import dev.dubhe.anvilcraft.client.renderer.blockentity.LaserBlockEntityRenderer;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.block.tile.AnimatedItemDisplayTableBlockEntity;
import icu.takeneko.nekoplus.block.tile.BatteryBlockEntity;
import icu.takeneko.nekoplus.block.tile.BlastCrystalBlockEntity;
import icu.takeneko.nekoplus.block.tile.GenericNetworkingPoleBlockEntity;
import icu.takeneko.nekoplus.block.tile.HighEnergyLaserBlockEntity;
import icu.takeneko.nekoplus.block.tile.HugeBatteryBlockEntity;
import icu.takeneko.nekoplus.block.tile.ParticleStabilizerBlockEntity;
import icu.takeneko.nekoplus.block.tile.ProgrammableLogicGateBlockEntity;
import icu.takeneko.nekoplus.block.tile.StellarEngineBlockEntity;
import icu.takeneko.nekoplus.block.tile.TardisBlockEntity;
import icu.takeneko.nekoplus.client.renderer.tesr.AnimatedItemDisplayTableRenderer;
import icu.takeneko.nekoplus.client.renderer.tesr.StellarEngineRenderer;
import icu.takeneko.nekoplus.client.renderer.tesr.TardisRenderer;

public class NPBlockEntities {
//    public static final BlockEntityEntry<AnvilonEmitterBlockEntity> ANVILION_EMITTER = NekoPlus.REGISTRUM
//        .blockEntity("anvilon_emitter", AnvilonEmitterBlockEntity::new)
//        .validBlock(NPBlocks.ANVILON_EMITTER_BLOCK::get)
//        .renderer(() -> AnvilonEmitterBlockEntityRenderer::new)
//        .register();

    public static final BlockEntityEntry<ParticleStabilizerBlockEntity> PARTICLE_STABILIZER = NekoPlus.REGISTRUM
        .blockEntity("particle_stabilizer", ParticleStabilizerBlockEntity::new)
        .validBlock(NPBlocks.PARTICLE_STABILIZER)
        .register();

    public static final BlockEntityEntry<AnimatedItemDisplayTableBlockEntity> ANIMATED_ITEM_DISPLAY_TABLE = NekoPlus.REGISTRUM
        .blockEntity("animated_item_display_table", AnimatedItemDisplayTableBlockEntity::new)
        .validBlock(NPBlocks.ANIMATED_ITEM_DISPLAY_TABLE)
        .renderer(() -> AnimatedItemDisplayTableRenderer::new)
        .register();

    public static final BlockEntityEntry<BatteryBlockEntity> BATTERY = NekoPlus.REGISTRUM
        .blockEntity("battery", BatteryBlockEntity::new)
        .validBlock(NPBlocks.BATTERY)
        .register();

    public static final BlockEntityEntry<HugeBatteryBlockEntity> HUGE_BATTERY = NekoPlus.REGISTRUM
        .blockEntity("huge_battery", HugeBatteryBlockEntity::new)
        .validBlock(NPBlocks.HUGE_BATTERY)
        .register();

    public static final BlockEntityEntry<GenericNetworkingPoleBlockEntity> GENERIC_NETWORKING_POLE = NekoPlus.REGISTRUM
        .blockEntity("generic_networking_pole", GenericNetworkingPoleBlockEntity::new)
        .validBlock(NPBlocks.GENERIC_NETWORKING_POLE)
        .register();

    public static final BlockEntityEntry<StellarEngineBlockEntity> STELLAR_ENGINE = NekoPlus.REGISTRUM
        .blockEntity("stellar_engine", StellarEngineBlockEntity::new)
        .validBlock(NPBlocks.STELLAR_ENGINE)
        .renderer(() -> StellarEngineRenderer::new)
        .register();

    public static final BlockEntityEntry<ProgrammableLogicGateBlockEntity> PROGRAMMABLE_LOGIC_GATE = NekoPlus.REGISTRUM
        .blockEntity("programmable_logic_gate", ProgrammableLogicGateBlockEntity::new)
        .validBlock(NPBlocks.PROGRAMMABLE_LOGIC_GATE)
        .register();

    public static final BlockEntityEntry<TardisBlockEntity> TARDIS = NekoPlus.REGISTRUM
        .blockEntity("tardis", TardisBlockEntity::new)
        .validBlock(NPBlocks.TARDIS)
        .renderer(() -> TardisRenderer::new)
        .register();

    public static final BlockEntityEntry<HighEnergyLaserBlockEntity> HIGH_ENERGY_LASER = NekoPlus.REGISTRUM
        .blockEntity("high_energy_laser", HighEnergyLaserBlockEntity::new)
        .validBlock(NPBlocks.HIGH_ENERGY_LASER)
        .renderer(() -> LaserBlockEntityRenderer::new)
        .register();

    public static final BlockEntityEntry<BlastCrystalBlockEntity> BLAST_CRYSTAL = NekoPlus.REGISTRUM
        .blockEntity("blast_crystal", BlastCrystalBlockEntity::new)
        .validBlocks(NPBlocks.BLAST_CRYSTAL, NPBlocks.CRACKED_BLAST_CRYSTAL, NPBlocks.DAMAGED_BLAST_CRYSTAL)
        .register();

    public static void setupRegistration() {
    }
}
