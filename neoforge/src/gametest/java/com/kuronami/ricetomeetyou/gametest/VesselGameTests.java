package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselContents;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class VesselGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allVesselsHaveBlockItems(GameTestHelper helper) {
        assertBlockItem(helper, ModBlocks.PLATE.get(), ModItems.PLATE.get());
        assertBlockItem(helper, ModBlocks.DONBURI.get(), ModItems.DONBURI.get());
        assertBlockItem(helper, ModBlocks.CHAWAN.get(), ModItems.CHAWAN.get());
        assertBlockItem(helper, ModBlocks.ISSHOBIN.get(), ModItems.ISSHOBIN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void platePlaceEatAndReturn(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.PLATE, ModBlocks.PLATE.get(), Items.SALMON);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donburiPlaceEatAndReturn(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.DONBURI, ModBlocks.DONBURI.get(), Items.COD);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chawanPlaceEatAndReturn(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.CHAWAN, ModBlocks.CHAWAN.get(), Items.SALMON);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isshobinSakeDrinkReturnsBottle(GameTestHelper helper) {
        placeEatAndReturn(helper, VesselCatalog.ISSHOBIN, ModBlocks.ISSHOBIN.get(), ModItems.SAKE.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allVesselsRejectBeyondCapacity(GameTestHelper helper) {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            VesselContents contents = new VesselContents(definition);
            for (int i = 0; i < definition.capacity(); i++) {
                float[] uv = uv(i, definition);
                check(helper, contents.place(uv[0], uv[1], new ItemStack(Items.SALMON)),
                        definition.id() + " refused a dish within capacity");
            }
            float[] extra = uv(definition.capacity(), definition);
            check(helper, !contents.place(extra[0], extra[1], new ItemStack(Items.SALMON)),
                    definition.id() + " accepted a dish beyond capacity");
            check(helper, contents.count() == definition.capacity(),
                    definition.id() + " changed the placed count at capacity");
        }
        helper.succeed();
    }

    private static void placeEatAndReturn(GameTestHelper helper, VesselDefinition definition,
                                          Block block, Item dish) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        check(helper, vessel != null, definition.id() + " has no block entity");
        VesselContents contents = vessel.contents();
        check(helper, contents.definition().id().equals(definition.id()),
                definition.id() + " block entity carries the wrong definition");

        for (int i = 0; i < definition.capacity(); i++) {
            float[] uv = uv(i, definition);
            check(helper, contents.place(uv[0], uv[1], new ItemStack(dish)),
                    definition.id() + " refused a dish within capacity");
        }
        check(helper, contents.count() == definition.capacity(),
                definition.id() + " did not hold its full capacity");

        for (int i = 0; i < definition.capacity(); i++) {
            check(helper, contents.eatNext().getItem() == dish,
                    definition.id() + " returned the wrong dish when eaten");
        }
        check(helper, contents.isEmpty(), definition.id() + " is not empty after eating everything");
        check(helper, contents.returnVessel(new ItemStack(block.asItem())).getItem() == block.asItem(),
                definition.id() + " did not return the empty vessel");
    }

    private static void assertBlockItem(GameTestHelper helper, Block block, Item item) {
        check(helper, item instanceof BlockItem, "vessel item is not a BlockItem");
        check(helper, ((BlockItem) item).getBlock() == block, "vessel item points to the wrong block");
    }

    private static float[] uv(int index, VesselDefinition definition) {
        int column = index % definition.columns();
        int row = index / definition.columns();
        return new float[]{
                (column + 0.5F) / definition.columns(),
                (row + 0.5F) / definition.rows()
        };
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
