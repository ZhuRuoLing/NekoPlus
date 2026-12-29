package icu.takeneko.nekoplus.gametest;

import dev.dubhe.anvilcraft.block.power.transmitting.TransmissionPoleBlock;
import dev.dubhe.anvilcraft.block.state.Vertical3PartHalf;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

final class NetworkingPoleGameTest {
    private NetworkingPoleGameTest() {
    }

    static void register(IEventBus eventBus, String modId) {
        Identifier testId = Identifier.fromNamespaceAndPath(modId, "networking_pole_upgrade");
        DeferredRegister<Consumer<GameTestHelper>> testFunctions = DeferredRegister.create(Registries.TEST_FUNCTION, modId);
        testFunctions.register(testId.getPath(), () -> helper -> upgrade(helper, modId));
        testFunctions.register(eventBus);
        eventBus.addListener((RegisterGameTestsEvent event) -> registerTest(event, testId));
    }

    private static void registerTest(RegisterGameTestsEvent event, Identifier testId) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(testId, new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> testData =
            new TestData<>(environment, testId.withPrefix("gametest/"), 100, 0, true);
        event.registerTest(testId, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, testId), testData));
    }

    private static void upgrade(GameTestHelper helper, String modId) {
        Identifier poleId = Identifier.fromNamespaceAndPath(modId, "generic_networking_pole");
        Identifier processorId = Identifier.fromNamespaceAndPath(modId, "advanced_processor");
        Block networkingPole = BuiltInRegistries.BLOCK.getValueOrThrow(ResourceKey.create(Registries.BLOCK, poleId));
        BlockEntityType<?> poleEntityType = BuiltInRegistries.BLOCK_ENTITY_TYPE.getValueOrThrow(
            ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, poleId));
        Item processor = BuiltInRegistries.ITEM.getValueOrThrow(ResourceKey.create(Registries.ITEM, processorId));

        BlockPos basePos = new BlockPos(1, 1, 1);
        BlockPos topPos = basePos.offset(Vertical3PartHalf.TOP.getOffset());
        BlockPos processorPos = topPos.above();
        TransmissionPoleBlock transmissionPole = ModBlocks.TRANSMISSION_POLE.get();
        BlockState baseState = transmissionPole.defaultBlockState();
        helper.setBlock(basePos, baseState);
        transmissionPole.setPlacedBy(helper.getLevel(), helper.absolutePos(basePos), baseState, null, ItemStack.EMPTY);

        ItemEntity processors = helper.spawnItem(processor, Vec3.atBottomCenterOf(processorPos));
        processors.setItem(new ItemStack(processor, 2));
        helper.setBlock(topPos.above(4), Blocks.ANVIL);

        helper.succeedWhen(() -> {
            for (Vertical3PartHalf part : Vertical3PartHalf.values()) {
                BlockPos partPos = basePos.offset(part.getOffset());
                helper.assertBlockPresent(networkingPole, partPos);
                helper.assertBlockProperty(partPos, TransmissionPoleBlock.HALF, part);
            }
            BlockEntity poleEntity = helper.getBlockEntity(basePos, BlockEntity.class);
            helper.assertTrue(poleEntity.getType() == poleEntityType, "Expected a networking pole block entity at the base");
            helper.assertTrue(processors.isAlive() && processors.getItem().is(processor)
                && processors.getItem().getCount() == 1, "The upgrade must consume exactly one advanced processor");
        });
    }
}
