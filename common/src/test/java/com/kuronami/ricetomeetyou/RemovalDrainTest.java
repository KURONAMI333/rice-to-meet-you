package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;

class RemovalDrainTest {

    private static BlockEntityType<?> dummyType() {
        //? if >=1.21.11 {
        /*return net.minecraft.world.level.block.entity.BlockEntityTypes.CHEST;
        *///?} else {
        return BlockEntityType.CHEST;
        //?}
    }

    private static final class TestPrepTable extends PrepTableBlockEntity {
        TestPrepTable() {
            super(dummyType(), BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        }
    }

    private static final class TestDevice extends DeviceBlockEntity {
        TestDevice() {
            super(dummyType(), BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        }
    }

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void prepTableDrainIsIdempotentAndLeavesNoContents() {
        PrepTableBlockEntity table = new TestPrepTable();
        table.setMaterial(new ItemStack(Items.SALMON));
        table.setSecond(new ItemStack(Items.WHEAT));
        table.setTool(new ItemStack(Items.IRON_SWORD));
        table.dropContents();
        assertTrue(table.material().isEmpty());
        assertTrue(table.second().isEmpty());
        assertTrue(table.tool().isEmpty());
        table.dropContents();
        assertTrue(table.material().isEmpty());
        assertTrue(table.second().isEmpty());
        assertTrue(table.tool().isEmpty());
    }

    @Test
    void deviceDrainIsIdempotentAndLeavesNoContents() {
        DeviceBlockEntity device = new TestDevice();
        device.insertItem(0, new ItemStack(Items.WHEAT, 2), false);
        device.insertItem(3, new ItemStack(Items.COOKED_SALMON), false);
        device.dropContents();
        for (int slot = 0; slot < device.slotCount(); slot++) {
            assertTrue(device.stackInSlot(slot).isEmpty(), "slot " + slot + " must be empty");
        }
        device.dropContents();
        for (int slot = 0; slot < device.slotCount(); slot++) {
            assertTrue(device.stackInSlot(slot).isEmpty(), "slot " + slot + " must stay empty");
        }
    }

    @Test
    void donabeVesselDrainIsIdempotentAndLeavesNoContents() {
        ServingVesselBlockEntity vessel = new ServingVesselBlockEntity(dummyType(), BlockPos.ZERO,
                Blocks.CHEST.defaultBlockState(), VesselCatalog.DONABE) {
        };
        vessel.contents().cellsForPersistence().put(0, new ItemStack(Items.MUSHROOM_STEW));
        vessel.contents().cellsForPersistence().put(1, new ItemStack(Items.RABBIT_STEW));
        assertEquals(2, vessel.contents().count());
        vessel.dropContents();
        assertEquals(0, vessel.contents().count());
        assertTrue(vessel.contents().isEmpty());
        vessel.dropContents();
        assertEquals(0, vessel.contents().count());
    }
}
