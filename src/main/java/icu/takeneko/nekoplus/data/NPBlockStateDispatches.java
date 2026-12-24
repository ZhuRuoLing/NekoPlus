package icu.takeneko.nekoplus.data;

import com.mojang.math.Quadrant;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.registrum.providers.generators.model.PropertyDispatchWrap;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.block.AnimatedItemDisplayTableBlock;
import icu.takeneko.nekoplus.block.BatteryBlock;
import icu.takeneko.nekoplus.block.CatAnvilBlock;
import icu.takeneko.nekoplus.block.GenericNetworkingPoleBlock;
import icu.takeneko.nekoplus.block.HighEnergyLaserBlock;
import icu.takeneko.nekoplus.block.HugeBatteryBlock;
import icu.takeneko.nekoplus.block.ParticleStabilizerBlock;
import icu.takeneko.nekoplus.block.ProgrammableLogicGateBlock;
import icu.takeneko.nekoplus.block.FatAnvilBlock;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Optional;

@SuppressWarnings("deprecation")
public class NPBlockStateDispatches {
    public static final TextureSlot SLOT_1 = TextureSlot.create("1");
    public static final TextureSlot SLOT_2 = TextureSlot.create("2");
    public static final TextureSlot SLOT_3 = TextureSlot.create("3");
    public static final TextureSlot SLOT_ALL = TextureSlot.create("all");
    public static final TextureSlot SLOT_OVERLAY = TextureSlot.create("overlay");

    public static NonNullBiConsumer<DataGenContext<Block, AnimatedItemDisplayTableBlock>, RegistrumBlockModelGenerator> animatedItemDisplayTable() {
        return (context, generator) -> {
            ModelTemplate template = new ModelTemplate(
                Optional.of(NekoPlus.location("block/animated_item_display_table_template")),
                Optional.empty(),
                SLOT_ALL
            );
            Identifier model = generator.withParent(template)
                .texture(SLOT_ALL, NekoPlus.location("block/animated_item_display_table"))
                .build(context.get());
            generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(context.get(), BlockModelGenerators.plainVariant(model))
            );
        };
    }

    public static final ModelTemplate PARTICLE_STABILIZER_MODEL = new ModelTemplate(
        Optional.of(NekoPlus.location("block/particle_stabilizer_template")),
        Optional.empty(),
        SLOT_1
    );

    public static final ModelTemplate HIGH_ENERGY_LASER_MODEL = new ModelTemplate(
        Optional.of(NekoPlus.location("block/high_energy_laser_template")),
        Optional.empty(),
        SLOT_3
    );

    public static final ModelTemplate HATCH_BASE_MODEL = new ModelTemplate(
        Optional.of(NekoPlus.location("block/hatch_template")),
        Optional.empty(),
        SLOT_ALL,
        SLOT_OVERLAY
    );

    public static final ModelTemplate BATTERY_MODEL = new ModelTemplate(
        Optional.of(NekoPlus.location("block/battery_parent")),
        Optional.empty(),
        SLOT_1,
        SLOT_2,
        SLOT_3
    );

    public static final ModelTemplate HUGE_BATTERY_MODEL = new ModelTemplate(
        Optional.of(NekoPlus.location("block/huge_battery_parent")),
        Optional.empty(),
        SLOT_1,
        SLOT_2,
        SLOT_3
    );

    public static NonNullBiConsumer<DataGenContext<Block, HighEnergyLaserBlock>, RegistrumBlockModelGenerator> highEnergyLaser() {
        return (context, generator) -> {
            Identifier textureOff = NekoPlus.location("block/high_energy_laser_off");
            Identifier textureOverload = NekoPlus.location("block/high_energy_laser_overload");
            Identifier texture = NekoPlus.location("block/high_energy_laser");

            Identifier normalModel = generator.withParent(HIGH_ENERGY_LASER_MODEL)
                .suffix("")
                .texture(SLOT_3, texture)
                .build(context.get());

            Identifier offModel = generator.withParent(HIGH_ENERGY_LASER_MODEL)
                .suffix("_off")
                .texture(SLOT_3, textureOff)
                .build(context.get());

            Identifier overloadModel = generator.withParent(HIGH_ENERGY_LASER_MODEL)
                .suffix("_overload")
                .texture(SLOT_3, textureOverload)
                .build(context.get());

            PropertyDispatchWrap.C3<MultiVariant, Boolean, Boolean, Direction> dispatch = PropertyDispatchWrap.initial(
                HighEnergyLaserBlock.POWERED,
                HighEnergyLaserBlock.OVERLOAD,
                HighEnergyLaserBlock.FACING
            );

            dispatch.generate((powered, overload, direction) -> {
                int yRot = direction.getAxis() != Direction.Axis.Y ? ((int) direction.toYRot() + 180) % 360 : 0;
                int xRot = 0;
                if (direction.getAxis() == Direction.Axis.Y) {
                    if (direction == Direction.DOWN) {
                        xRot = 180;
                    }
                } else {
                    xRot = 90;
                }
                VariantMutator mutator = VariantMutator.X_ROT
                    .withValue(Quadrant.parseJson(xRot))
                    .then(
                        VariantMutator.Y_ROT
                            .withValue(Quadrant.parseJson(yRot))
                    );
                if (powered) {
                    return BlockModelGenerators.plainVariant(offModel).with(mutator);
                }
                if (overload) {
                    return BlockModelGenerators.plainVariant(overloadModel).with(mutator);
                }
                return BlockModelGenerators.plainVariant(normalModel).with(mutator);
            });

            generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(context.get())
                    .with(dispatch.dispatch())
            );
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ParticleStabilizerBlock>, RegistrumBlockModelGenerator> particleStabilizer() {
        return (context, generator) -> {
            Identifier normalModel = generator.withParent(PARTICLE_STABILIZER_MODEL)
                .suffix("")
                .texture(SLOT_1, NekoPlus.location("block/particle_stabilizer"))
                .build(context.get());

            Identifier overloadModel = generator.withParent(PARTICLE_STABILIZER_MODEL)
                .suffix("_overload")
                .texture(SLOT_1, NekoPlus.location("block/particle_stabilizer_overload"))
                .build(context.get());

            Identifier freezingModel = generator.withParent(PARTICLE_STABILIZER_MODEL)
                .suffix("_freezing")
                .texture(SLOT_1, NekoPlus.location("block/particle_stabilizer_freezing"))
                .build(context.get());

            MultiVariantGenerator variantGenerator = MultiVariantGenerator.dispatch(context.get())
                .with(
                    PropertyDispatchWrap.initial(ParticleStabilizerBlock.OVERLOAD, ParticleStabilizerBlock.COOLING)
                        .select(
                            true,
                            false,
                            BlockModelGenerators.plainVariant(overloadModel)
                        )
                        .select(
                            true,
                            true,
                            BlockModelGenerators.plainVariant(overloadModel)
                        )
                        .select(
                            false,
                            true,
                            BlockModelGenerators.plainVariant(freezingModel)
                        )
                        .select(
                            false,
                            false,
                            BlockModelGenerators.plainVariant(normalModel)
                        )
                        .dispatch()
                );
            generator.blockStateOutput.accept(variantGenerator);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ProgrammableLogicGateBlock>, RegistrumBlockModelGenerator> programmableLogicGate() {
        return (context, generator) -> {
            Identifier gateModel = NekoPlus.location("block/programmable_logic_gate");
            Identifier torchOnModel = NekoPlus.location("block/programmable_logic_gate_torch_on");
            Identifier torchOffModel = NekoPlus.location("block/programmable_logic_gate_torch_off");

            MultiPartGenerator gen = MultiPartGenerator.multiPart(context.get());

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int yRot = ((int) direction.toYRot() + 180) % 360;
                MultiVariant gateVariant = BlockModelGenerators.plainVariant(gateModel)
                    .with(VariantMutator.Y_ROT.withValue(Quadrant.parseJson(yRot)));
                gen.with(
                    condition().term(ProgrammableLogicGateBlock.FACING, direction),
                    gateVariant
                );

                int yRotE = 0;
                for (BooleanProperty p : ProgrammableLogicGateBlock.PROPERTIES_ENABLE) {
                    int yR = yRotE + yRot;
                    MultiVariant torchOnVariant = BlockModelGenerators.plainVariant(torchOnModel)
                        .with(VariantMutator.Y_ROT.withValue(Quadrant.parseJson(yR)));
                    MultiVariant torchOffVariant = BlockModelGenerators.plainVariant(torchOffModel)
                        .with(VariantMutator.Y_ROT.withValue(Quadrant.parseJson(yR)));

                    gen.with(
                        condition().term(p, true).term(ProgrammableLogicGateBlock.FACING, direction),
                        torchOnVariant
                    ).with(
                        condition().term(p, false).term(ProgrammableLogicGateBlock.FACING, direction),
                        torchOffVariant
                    );

                    yRotE += 90;
                }
            }
            generator.blockStateOutput.accept(gen);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, FatAnvilBlock>, RegistrumBlockModelGenerator> titaniumAlloyAnvil() {
        return (context, generator) -> {
            Identifier modelId = NekoPlus.location("block/titanium_alloy_anvil");

            PropertyDispatchWrap.C1<MultiVariant, Direction> dispatch = PropertyDispatchWrap.initial(
                AnvilBlock.FACING
            );

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int yRot = ((int) direction.toYRot()) % 360;
                dispatch.select(
                    direction,
                    BlockModelGenerators.plainVariant(modelId)
                        .with(VariantMutator.Y_ROT.withValue(Quadrant.parseJson(yRot)))
                );
            }

            generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(context.get())
                    .with(dispatch.dispatch())
            );
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, CatAnvilBlock>, RegistrumBlockModelGenerator> catAnvil() {
        return (ctx, gen) -> {
            var modelId = NekoPlus.location("block/cat_anvil");

            var dispatchWrap = PropertyDispatchWrap.initial(
                AnvilBlock.FACING
            );

            for (var direction : Direction.Plane.HORIZONTAL) {
                int yRot = ((int) direction.toYRot()) % 360;
                dispatchWrap.select(
                    direction,
                    BlockModelGenerators.plainVariant(modelId)
                        .with(VariantMutator.Y_ROT.withValue(Quadrant.parseJson(yRot)))
                );
            }

            gen.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ctx.get())
                    .with(dispatchWrap.dispatch())
            );
        };
    }

    public static ConditionBuilder condition() {
        return new ConditionBuilder();
    }

    public static NonNullBiConsumer<DataGenContext<Block, GenericNetworkingPoleBlock>, RegistrumBlockModelGenerator> genericNetworkingPole() {
        return (ctx, gen) -> {
            EnumProperty<Vertical3PartHalf> half = GenericNetworkingPoleBlock.HALF;
            BooleanProperty overload = GenericNetworkingPoleBlock.OVERLOAD;
            Identifier base = Identifier.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_base");
            Identifier mid = Identifier.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_mid");
            Identifier top = Identifier.fromNamespaceAndPath("anvilcraft", "block/transmission_pole_top");
            Identifier baseLights = NekoPlus.location("block/generic_networking_pole_bottom");
            Identifier topLight = NekoPlus.location("block/generic_networking_pole_top");
            TextureSlot lights = TextureSlot.create("lights");
            Identifier overloadLights = gen.withParent(new ModelTemplate(Optional.of(baseLights), Optional.empty(), lights))
                .suffix("_bottom_overload")
                .texture(lights, NekoPlus.location("block/battery_lights_overload"))
                .build(ctx.get());

            gen.blockStateOutput.accept(
                MultiPartGenerator.multiPart(ctx.get())
                    .with(condition().term(half, Vertical3PartHalf.BOTTOM), BlockModelGenerators.plainVariant(base))
                    .with(condition().term(half, Vertical3PartHalf.BOTTOM).term(overload, false),
                        BlockModelGenerators.plainVariant(baseLights))
                    .with(condition().term(half, Vertical3PartHalf.BOTTOM).term(overload, true),
                        BlockModelGenerators.plainVariant(overloadLights))
                    .with(condition().term(half, Vertical3PartHalf.MID), BlockModelGenerators.plainVariant(mid))
                    .with(condition().term(half, Vertical3PartHalf.TOP), BlockModelGenerators.plainVariant(top))
                    .with(condition().term(half, Vertical3PartHalf.TOP), BlockModelGenerators.plainVariant(topLight))
            );
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, HugeBatteryBlock>, RegistrumBlockModelGenerator> hugeBattery() {
        return (ctx, gen) -> {
            Identifier normalModel = gen.withParent(HUGE_BATTERY_MODEL)
                .suffix("")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights"))
                .build(ctx.get());

            Identifier overloadModel = gen.withParent(HUGE_BATTERY_MODEL)
                .suffix("_overload")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights_overload"))
                .build(ctx.get());

            Identifier dischargingModel = gen.withParent(HUGE_BATTERY_MODEL)
                .suffix("_discharging")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights_discharging"))
                .build(ctx.get());

            MultiVariantGenerator variantGenerator = MultiVariantGenerator.dispatch(ctx.get())
                .with(
                    PropertyDispatchWrap.initial(
                            HugeBatteryBlock.OVERLOAD,
                            HugeBatteryBlock.DISCHARGING,
                            HugeBatteryBlock.PART
                        ).generate((overload, discharging, part) -> {
                            if (part != Cube3x3PartHalf.MID_CENTER) {
                                return BlockModelGenerators.plainVariant(NekoPlus.location("block/huge_battery_part"));
                            }
                            if (overload) {
                                return BlockModelGenerators.plainVariant(overloadModel);
                            }
                            if (discharging){
                                return BlockModelGenerators.plainVariant(dischargingModel);
                            }
                            return BlockModelGenerators.plainVariant(normalModel);
                        })
                );
            gen.blockStateOutput.accept(variantGenerator);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, BatteryBlock>, RegistrumBlockModelGenerator> battery() {
        return (ctx, gen) -> {
            Identifier normalModel = gen.withParent(BATTERY_MODEL)
                .suffix("")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights"))
                .build(ctx.get());

            Identifier overloadModel = gen.withParent(BATTERY_MODEL)
                .suffix("_overload")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights_overload"))
                .build(ctx.get());

            Identifier dischargingModel = gen.withParent(BATTERY_MODEL)
                .suffix("_discharging")
                .texture(SLOT_1, NekoPlus.location("block/battery_cells"))
                .texture(SLOT_2, NekoPlus.location("block/battery"))
                .texture(SLOT_3, NekoPlus.location("block/battery_lights_discharging"))
                .build(ctx.get());

            MultiVariantGenerator variantGenerator = MultiVariantGenerator.dispatch(ctx.get())
                .with(
                    PropertyDispatchWrap.initial(BatteryBlock.OVERLOAD, BatteryBlock.DISCHARGING)
                        .select(
                            true,
                            false,
                            BlockModelGenerators.plainVariant(overloadModel)
                        )
                        .select(
                            true,
                            true,
                            BlockModelGenerators.plainVariant(overloadModel)
                        )
                        .select(
                            false,
                            true,
                            BlockModelGenerators.plainVariant(dischargingModel)
                        )
                        .select(
                            false,
                            false,
                            BlockModelGenerators.plainVariant(normalModel)
                        )
                        .dispatch()
                );
            gen.blockStateOutput.accept(variantGenerator);
        };
    }
}
