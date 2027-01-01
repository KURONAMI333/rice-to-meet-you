package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P4bDishes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P4-B: たこ焼き器・中間品・たこ焼き3品。作る→出来→皿に盛る→食べる→器が戻る。 */
@GameTestHolder("rice_to_meet_you")
public class P4bGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP4bRecipeLoads(GameTestHelper helper) {
        DeviceRecipe batter = deviceRecipe(helper, "fermentation/takoyaki_batter");
        check(helper, batter.result().getItem() == ModItems.TAKOYAKI_BATTER.get(),
                "the vat does not make takoyaki batter");
        check(helper, batter.ingredients().size() == 3, "the batter needs flour, egg and dashi");
        check(helper, !batter.requiresHandWork(), "the batter should be a waiting recipe");

        DeviceRecipe grilled = deviceRecipe(helper, "takoyaki/grilled_takoyaki");
        check(helper, grilled.result().getItem() == ModItems.GRILLED_TAKOYAKI.get(),
                "the takoyaki plate does not make grilled takoyaki");
        check(helper, grilled.ingredients().size() == 3, "grilled takoyaki needs three ingredients");
        check(helper, grilled.requiresHandWork() && grilled.resultCarriesQuality(),
                "the grilled takoyaki does not use hand work or carry quality");
        check(helper, grilled.hasPoorResult() && grilled.poorResult().getItem() == grilled.result().getItem(),
                "a poor batch should still be grilled takoyaki with poor quality");

        var holder = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/chopped_octopus"));
        check(helper, holder.isPresent(), "the prep table recipe for chopped octopus is missing");
        PrepTableRecipe chopped = (PrepTableRecipe) holder.orElseThrow().value();
        check(helper, chopped.result().getItem() == ModItems.CHOPPED_OCTOPUS.get(),
                "the prep table does not chop octopus");

        check(helper, ModItems.TAKOYAKI_PLATE.get() instanceof BlockItem blockItem
                        && blockItem.getBlock() == ModBlocks.TAKOYAKI_PLATE.get(),
                "the takoyaki plate block item does not point at its block");
        check(helper, P4bDishes.ALL.size() == 3, "the three takoyaki dishes are not registered");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vatMixesFlourEggAndDashiIntoBatter(GameTestHelper helper) {
        plainDevice(helper, ModBlocks.SHIKOMI_DARU.get());
        insert(helper, ModItems.WHEAT_FLOUR.get(), Items.EGG, ModItems.DASHI.get());
        try {
            DeviceBlockEntity device = helper.getBlockEntity(POS);
            tick(device, 60);
            check(helper, output(device).is(ModItems.TAKOYAKI_BATTER.get()),
                    "the vat did not mix flour, egg and dashi into batter");
        } finally {
            reset();
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableChopsOctopusWithGinger(GameTestHelper helper) {
        faceTable(helper);
        clearDrops(helper);
        BlockState state = helper.getBlockState(TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        placeOnTable(helper, state, abs, 0.625D, new ItemStack(ModItems.RAW_OCTOPUS.get()));
        placeOnTable(helper, state, abs, 0.875D, new ItemStack(ModItems.RED_GINGER.get()));
        check(helper, state.useItemOn(new ItemStack(ModItems.KNIFE.get()), helper.getLevel(), player(helper),
                        InteractionHand.MAIN_HAND, secondHit(abs)) == ItemInteractionResult.SUCCESS,
                "the knife did not chop the octopus");
        ItemStack chopped = takeDrop(helper, ModItems.CHOPPED_OCTOPUS.get());
        check(helper, chopped.getItem() == ModItems.CHOPPED_OCTOPUS.get(),
                "the prep table did not make chopped octopus");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void takoyakiPlateNeedsHeatAndTurnWork(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.TAKOYAKI_PLATE.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(POS);
        check(helper, !device.holdsFluid(), "the takoyaki plate should not hold a fluid");
        check(helper, device.deviceKind().needsHeat(), "the takoyaki plate does not need heat");
        check(helper, device.deviceKind().handWorkType() == HandWorkType.TURN,
                "the takoyaki plate does not use the turn hand work");
        insert(helper, ModItems.TAKOYAKI_BATTER.get(), ModItems.CHOPPED_OCTOPUS.get(),
                ModItems.TEMPURA_CRUMBS.get());

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, output(device).isEmpty(), "the takoyaki plate cooked without a heat source");
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
            tick(device, 60);
            check(helper, output(device).isEmpty(), "the takoyaki plate cooked without the turn work");

            Player player = player(helper);
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                            .consumesAction(),
                    "the bare hand did not start the turn work");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).getItem() == ModItems.GRILLED_TAKOYAKI.get(),
                    "the turn work did not finish the takoyaki");
            check(helper, ModDataComponents.getQuality(output(device)) == Quality.SUPERB,
                    "all-great work did not make superb takoyaki");
        } finally {
            reset();
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorTurnStillMakesGrilledTakoyakiWithPoorQuality(GameTestHelper helper) {
        heatDevice(helper, ModBlocks.TAKOYAKI_PLATE.get());
        insert(helper, ModItems.TAKOYAKI_BATTER.get(), ModItems.CHOPPED_OCTOPUS.get(),
                ModItems.TEMPURA_CRUMBS.get());
        try {
            DeviceBlockEntity device = helper.getBlockEntity(POS);
            Player player = player(helper);
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper));
            finish(device, player, CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS);
            check(helper, output(device).getItem() == ModItems.GRILLED_TAKOYAKI.get(),
                    "a poor batch did not make grilled takoyaki");
            check(helper, ModDataComponents.getQuality(output(device)) == Quality.POOR,
                    "a poor batch did not carry poor quality");
        } finally {
            reset();
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyTakoyakiDishIsServedAndEatenAndThePlateReturns(GameTestHelper helper) {
        List<Item[]> menus = List.of(
                new Item[] { ModItems.TAKOYAKI.get(), ModItems.OKONOMI_SAUCE.get(),
                        ModItems.MAYONNAISE.get(), ModItems.KATSUOBUSHI.get() },
                new Item[] { ModItems.NEGITAKO.get(), scallion(), ModItems.SOY_SAUCE.get() },
                new Item[] { ModItems.CHEESE_MENTAIKO_TAKOYAKI.get(), ModItems.CHEESE.get(),
                        ModItems.MENTAIKO.get() });
        List<FixedDish> definitions = P4bDishes.ALL;
        for (int i = 0; i < menus.size(); i++) {
            Item[] menu = menus.get(i);
            FixedDish definition = definitions.get(i);
            check(helper, !definition.effects().isEmpty(), menu[0] + " has no effect assigned");
            check(helper, definition.ingredients().size() == menu.length,
                    menu[0] + " has the wrong number of parts");
            check(helper, definition.ingredients().contains("rice_to_meet_you:grilled_takoyaki"),
                    menu[0] + " has no grilled takoyaki");

            helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
            Player server = player(helper);
            ItemStack dish = quality(menu[0], Quality.SUPERB);
            server.setItemInHand(InteractionHand.MAIN_HAND, dish.copy());
            check(helper, helper.getBlockState(VESSEL).useItemOn(dish, helper.getLevel(), server,
                            InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, 0))
                            == ItemInteractionResult.SUCCESS,
                    "the plate refused " + menu[0]);
            VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == menu[0],
                    "the plate did not hold " + menu[0]);
            check(helper, vessel.contents().placedItems().get(0).has(DataComponents.FOOD),
                    menu[0] + " is not edible");
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0))
                            == Quality.SUPERB,
                    menu[0] + " lost the grilled takoyaki quality");

            Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
            int bites = com.kuronami.ricetomeetyou.dish.DishPortions.maxPortionsOn("plate", new ItemStack(menu[0]));
            for (int b = 0; b < bites; b++) {
                check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater,
                                hitFor(helper, VESSEL, 0)) == InteractionResult.SUCCESS,
                        "the plate refused to serve " + menu[0] + " bite " + (b + 1));
            }
            check(helper, vessel.contents().isEmpty(),
                    "the plate was not empty after finishing " + menu[0]);
            check(helper, helper.getBlockState(VESSEL).is(ModBlocks.PLATE.get()),
                    "the plate was removed after " + menu[0]);
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void takoyakiDishesAreAssembledFromPartsOnThePlate(GameTestHelper helper) {
        List<Item[]> parts = List.of(
                new Item[] { ModItems.GRILLED_TAKOYAKI.get(), ModItems.OKONOMI_SAUCE.get(),
                        ModItems.MAYONNAISE.get(), ModItems.KATSUOBUSHI.get() },
                new Item[] { ModItems.GRILLED_TAKOYAKI.get(), scallion(), ModItems.SOY_SAUCE.get() },
                new Item[] { ModItems.GRILLED_TAKOYAKI.get(), ModItems.CHEESE.get(), ModItems.MENTAIKO.get() });
        List<Item> expected = List.of(ModItems.TAKOYAKI.get(), ModItems.NEGITAKO.get(),
                ModItems.CHEESE_MENTAIKO_TAKOYAKI.get());
        int[] cells = { 0, 2, 6, 8 };
        for (int i = 0; i < parts.size(); i++) {
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
            helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
            Item[] set = parts.get(i);
            for (int j = 0; j < set.length; j++) {
                Player cook = player(helper);
                ItemStack part = j == 0 ? quality(set[j], Quality.FINE) : new ItemStack(set[j]);
                cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
                check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                                InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, cells[j]))
                                == ItemInteractionResult.SUCCESS,
                        "the plate refused the part " + set[j]);
            }
            VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == expected.get(i),
                    "the parts on the plate did not become " + expected.get(i) + ": " + vessel.contents().placedItems());
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                    expected.get(i) + " did not keep the grilled takoyaki quality");
        }
        done(helper);
    }

    private static Item scallion() {
        return ModCrops.produce("scallion").asItem();
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static void plainDevice(GameTestHelper helper, Block block) {
        helper.setBlock(POS, block.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
    }

    private static void heatDevice(GameTestHelper helper, Block block) {
        helper.setBlock(POS, block.defaultBlockState());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
    }

    private static void insert(GameTestHelper helper, Item... items) {
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, port != null, "no item port on the device");
        for (int i = 0; i < items.length; i++) {
            port.insertItem(DeviceBlockEntity.INPUT_A + i, new ItemStack(items[i]), false);
        }
    }

    private static ItemStack output(DeviceBlockEntity device) {
        return device.stackInSlot(DeviceBlockEntity.OUTPUT);
    }

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void finish(DeviceBlockEntity device, Player player, CheckOutcome... outcomes) {
        WorkRecordManager.complete(player.getUUID(), Vec3.atCenterOf(device.getBlockPos()),
                device.getBlockPos(), List.of(outcomes), device);
        tick(device, 60);
    }

    private static void faceTable(GameTestHelper helper) {
        for (int dx = -1; dx <= 1; dx++) {
            helper.setBlock(TABLE.offset(dx, 0, 0), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static void placeOnTable(GameTestHelper helper, BlockState state, BlockPos abs,
                                     double z, ItemStack stack) {
        check(helper, state.useItemOn(stack.copy(), helper.getLevel(), player(helper),
                        InteractionHand.MAIN_HAND, new BlockHitResult(
                                new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + z),
                                Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS,
                "the material was not placed on the table at " + z);
    }

    private static BlockHitResult secondHit(BlockPos abs) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.875D),
                Direction.UP, abs, false);
    }

    private static ItemStack takeDrop(GameTestHelper helper, Item expected) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            if (entity.getItem().getItem() == expected) {
                ItemStack taken = entity.getItem().copy();
                clearDrops(helper);
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        return hitFor(helper, POS, 0);
    }

    private static BlockHitResult hitFor(GameTestHelper helper, BlockPos local, int cell) {
        BlockPos abs = helper.absolutePos(local);
        int column = cell % 3;
        int row = cell / 3;
        return new BlockHitResult(new Vec3(abs.getX() + (column + 0.5D) / 3.0D,
                abs.getY() + 1.0D, abs.getZ() + (row + 0.5D) / 3.0D), Direction.UP, abs, false);
    }

    private static void reset() {
        WaitTime.setSpeedMultiplierOverride(null);
    }

    private static void done(GameTestHelper helper) {
        reset();
        WorkRecordManager.discard(UUID.fromString("00000000-0000-0000-0000-000000000001"), POS);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
