package icu.takeneko.nekoplus.data;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumBlockstateProvider;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.block.AnimatedItemDisplayTableBlock;
import icu.takeneko.nekoplus.block.BatteryBlock;
import icu.takeneko.nekoplus.block.CatAnvilBlock;
import icu.takeneko.nekoplus.block.FatAnvilBlock;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import icu.takeneko.nekoplus.block.HighEnergyLaserBlock;
import icu.takeneko.nekoplus.block.HugeBatteryBlock;
import icu.takeneko.nekoplus.block.NickelPressurePlateBlock;
import icu.takeneko.nekoplus.block.ParticleStabilizerBlock;
import icu.takeneko.nekoplus.block.ProgrammableLogicGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;

public class NPBlockStateDispatches {
    public static NonNullBiConsumer<DataGenContext<Block, AnimatedItemDisplayTableBlock>, RegistrumBlockstateProvider> animatedItemDisplayTable() {
        return (context, provider) -> {
            BlockModelBuilder model = provider.models()
                .withExistingParent(context.getName(), NekoPlus.location("block/animated_item_display_table_template"))
                .texture("all", NekoPlus.location("block/animated_item_display_table"));
            provider.simpleBlock(context.get(), model);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, HighEnergyLaserBlock>, RegistrumBlockstateProvider> highEnergyLaser() {
        return (context, provider) -> {
            ResourceLocation template = NekoPlus.location("block/high_energy_laser_template");
            BlockModelBuilder normalModel = provider.models()
                .withExistingParent(context.getName(), template)
                .texture("3", NekoPlus.location("block/high_energy_laser"));
            BlockModelBuilder offModel = provider.models()
                .withExistingParent(context.getName() + "_off", template)
                .texture("3", NekoPlus.location("block/high_energy_laser_off"));
            BlockModelBuilder overloadModel = provider.models()
                .withExistingParent(context.getName() + "_overload", template)
                .texture("3", NekoPlus.location("block/high_energy_laser_overload"));

            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                boolean powered = blockState.getValue(HighEnergyLaserBlock.POWERED);
                boolean overload = blockState.getValue(HighEnergyLaserBlock.OVERLOAD);
                Direction direction = blockState.getValue(HighEnergyLaserBlock.FACING);
                int yRot = direction.getAxis() != Direction.Axis.Y ? ((int) direction.toYRot() + 180) % 360 : 0;
                int xRot = 0;
                if (direction.getAxis() == Direction.Axis.Y) {
                    if (direction == Direction.DOWN) {
                        xRot = 180;
                    }
                } else {
                    xRot = 90;
                }
                BlockModelBuilder model;
                if (powered) {
                    model = offModel;
                } else if (overload) {
                    model = overloadModel;
                } else {
                    model = normalModel;
                }
                return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationX(xRot)
                    .rotationY(yRot)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ParticleStabilizerBlock>, RegistrumBlockstateProvider> particleStabilizer() {
        return (context, provider) -> {
            ResourceLocation template = NekoPlus.location("block/particle_stabilizer_template");
            BlockModelBuilder normalModel = provider.models()
                .withExistingParent(context.getName(), template)
                .texture("1", NekoPlus.location("block/particle_stabilizer"));
            BlockModelBuilder overloadModel = provider.models()
                .withExistingParent(context.getName() + "_overload", template)
                .texture("1", NekoPlus.location("block/particle_stabilizer_overload"));
            BlockModelBuilder freezingModel = provider.models()
                .withExistingParent(context.getName() + "_freezing", template)
                .texture("1", NekoPlus.location("block/particle_stabilizer_freezing"));

            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                boolean overload = blockState.getValue(ParticleStabilizerBlock.OVERLOAD);
                boolean cooling = blockState.getValue(ParticleStabilizerBlock.COOLING);
                BlockModelBuilder model;
                if (overload) {
                    model = overloadModel;
                } else if (cooling) {
                    model = freezingModel;
                } else {
                    model = normalModel;
                }
                return ConfiguredModel.builder()
                    .modelFile(model)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ProgrammableLogicGateBlock>, RegistrumBlockstateProvider> programmableLogicGate() {
        return (context, provider) -> {
            ModelFile gateModel = provider.models().getExistingFile(NekoPlus.location("block/programmable_logic_gate"));
            ModelFile torchOnModel = provider.models().getExistingFile(NekoPlus.location("block/programmable_logic_gate_torch_on"));
            ModelFile torchOffModel = provider.models().getExistingFile(NekoPlus.location("block/programmable_logic_gate_torch_off"));

            MultiPartBlockStateBuilder builder = provider.getMultipartBuilder(context.get());
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int yRot = ((int) direction.toYRot() + 180) % 360;
                builder.part()
                    .modelFile(gateModel)
                    .rotationY(yRot)
                    .addModel()
                    .condition(ProgrammableLogicGateBlock.FACING, direction)
                    .end();

                int yRotOffset = 0;
                for (BooleanProperty property : ProgrammableLogicGateBlock.PROPERTIES_ENABLE) {
                    int torchYRot = (yRotOffset + yRot) % 360;
                    builder.part()
                        .modelFile(torchOnModel)
                        .rotationY(torchYRot)
                        .addModel()
                        .condition(ProgrammableLogicGateBlock.FACING, direction)
                        .condition(property, true)
                        .end();
                    builder.part()
                        .modelFile(torchOffModel)
                        .rotationY(torchYRot)
                        .addModel()
                        .condition(ProgrammableLogicGateBlock.FACING, direction)
                        .condition(property, false)
                        .end();
                    yRotOffset += 90;
                }
            }
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, FatAnvilBlock>, RegistrumBlockstateProvider> titaniumAlloyAnvil() {
        return (context, provider) -> {
            ModelFile modelFile = provider.models().getExistingFile(NekoPlus.location("block/titanium_alloy_anvil"));
            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                Direction direction = blockState.getValue(AnvilBlock.FACING);
                int yRot = ((int) direction.toYRot()) % 360;
                return ConfiguredModel.builder()
                    .modelFile(modelFile)
                    .rotationY(yRot)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, CatAnvilBlock>, RegistrumBlockstateProvider> catAnvil() {
        return (context, provider) -> {
            ModelFile modelFile = provider.models().getExistingFile(NekoPlus.location("block/cat_anvil"));
            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                Direction direction = blockState.getValue(AnvilBlock.FACING);
                int yRot = ((int) direction.toYRot()) % 360;
                return ConfiguredModel.builder()
                    .modelFile(modelFile)
                    .rotationY(yRot)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, GenericNetworkingPoleBlock>, RegistrumBlockstateProvider> genericNetworkingPole() {
        return (context, provider) -> {
            EnumProperty<Vertical3PartHalf> half = GenericNetworkingPoleBlock.HALF;
            BooleanProperty overload = GenericNetworkingPoleBlock.OVERLOAD;
            ModelFile base = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_base"));
            ModelFile mid = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_mid"));
            ModelFile top = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_top"));
            ResourceLocation baseLightsLocation = NekoPlus.location("block/generic_networking_pole_bottom");
            ModelFile baseLights = provider.models().getExistingFile(baseLightsLocation);
            ModelFile topLight = provider.models().getExistingFile(NekoPlus.location("block/generic_networking_pole_top"));
            ModelFile overloadLights = provider.models()
                .withExistingParent(context.getName() + "_bottom_overload", baseLightsLocation)
                .texture("lights", NekoPlus.location("block/battery_lights_overload"));

            provider.getMultipartBuilder(context.get())
                .part()
                .modelFile(base)
                .addModel()
                .condition(half, Vertical3PartHalf.BOTTOM)
                .end()
                .part()
                .modelFile(baseLights)
                .addModel()
                .condition(half, Vertical3PartHalf.BOTTOM)
                .condition(overload, false)
                .end()
                .part()
                .modelFile(overloadLights)
                .addModel()
                .condition(half, Vertical3PartHalf.BOTTOM)
                .condition(overload, true)
                .end()
                .part()
                .modelFile(mid)
                .addModel()
                .condition(half, Vertical3PartHalf.MID)
                .end()
                .part()
                .modelFile(top)
                .addModel()
                .condition(half, Vertical3PartHalf.TOP)
                .end()
                .part()
                .modelFile(topLight)
                .addModel()
                .condition(half, Vertical3PartHalf.TOP)
                .end();
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, HugeBatteryBlock>, RegistrumBlockstateProvider> hugeBattery() {
        return (context, provider) -> {
            ResourceLocation parent = NekoPlus.location("block/huge_battery_parent");
            ResourceLocation cells = NekoPlus.location("block/battery_cells");
            ResourceLocation casing = NekoPlus.location("block/battery");
            BlockModelBuilder normalModel = provider.models()
                .withExistingParent(context.getName(), parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights"));
            BlockModelBuilder overloadModel = provider.models()
                .withExistingParent(context.getName() + "_overload", parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights_overload"));
            BlockModelBuilder dischargingModel = provider.models()
                .withExistingParent(context.getName() + "_discharging", parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights_discharging"));
            ModelFile partModel = provider.models().getExistingFile(NekoPlus.location("block/huge_battery_part"));

            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                Cube3x3PartHalf part = blockState.getValue(HugeBatteryBlock.PART);
                if (part != Cube3x3PartHalf.MID_CENTER) {
                    return ConfiguredModel.builder()
                        .modelFile(partModel)
                        .build();
                }
                boolean overload = blockState.getValue(HugeBatteryBlock.OVERLOAD);
                boolean discharging = blockState.getValue(HugeBatteryBlock.DISCHARGING);
                BlockModelBuilder model;
                if (overload) {
                    model = overloadModel;
                } else if (discharging) {
                    model = dischargingModel;
                } else {
                    model = normalModel;
                }
                return ConfiguredModel.builder()
                    .modelFile(model)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, BatteryBlock>, RegistrumBlockstateProvider> battery() {
        return (context, provider) -> {
            ResourceLocation parent = NekoPlus.location("block/battery_parent");
            ResourceLocation cells = NekoPlus.location("block/battery_cells");
            ResourceLocation casing = NekoPlus.location("block/battery");
            BlockModelBuilder normalModel = provider.models()
                .withExistingParent(context.getName(), parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights"));
            BlockModelBuilder overloadModel = provider.models()
                .withExistingParent(context.getName() + "_overload", parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights_overload"));
            BlockModelBuilder dischargingModel = provider.models()
                .withExistingParent(context.getName() + "_discharging", parent)
                .texture("1", cells)
                .texture("2", casing)
                .texture("3", NekoPlus.location("block/battery_lights_discharging"));

            provider.getVariantBuilder(context.get()).forAllStates(blockState -> {
                boolean overload = blockState.getValue(BatteryBlock.OVERLOAD);
                boolean discharging = blockState.getValue(BatteryBlock.DISCHARGING);
                BlockModelBuilder model;
                if (overload) {
                    model = overloadModel;
                } else if (discharging) {
                    model = dischargingModel;
                } else {
                    model = normalModel;
                }
                return ConfiguredModel.builder()
                    .modelFile(model)
                    .build();
            });
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, SlabBlock>, RegistrumBlockstateProvider> cutTitaniumAlloySlab() {
        return (context, provider) -> {
            ResourceLocation texture = NekoPlus.location("block/cut_titanium_alloy_block");
            provider.slabBlock(context.get(), texture, texture);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, StairBlock>, RegistrumBlockstateProvider> cutTitaniumAlloyStair() {
        return (context, provider) -> {
            ResourceLocation texture = NekoPlus.location("block/cut_titanium_alloy_block");
            provider.stairsBlock(context.get(), texture);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, NickelPressurePlateBlock>, RegistrumBlockstateProvider> nickelPressurePlate() {
        return (context, provider) -> provider.pressurePlateBlock(
            context.get(),
            NekoPlus.location("block/nickel_block")
        );
    }
}
