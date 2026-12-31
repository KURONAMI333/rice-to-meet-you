package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Farmer's Delight と同居した時の相互運用（T1-07）。
 *
 * <p>このクラスは {@code rice_to_meet_you_compat} 名前空間で走る。通常の
 * {@code runGameTestServer} では名前空間が有効にならないため走らず、FD 入りの
 * {@code runGameTestServerCompat} でだけ走る。FD のクラスは直接参照せず、レジストリ引きと
 * バニラのインタラクションだけで実物の FD ブロック・アイテムに触る。
 */
@GameTestHolder("rice_to_meet_you_compat")
public class FarmersDelightCompatGameTests {

    private static final BlockPos DEVICE = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final TagKey<Item> COMMON_KNIFE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
    private static final TagKey<Item> COOKED_RICE_TAG = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "cooked_rice"));

    /** (a) FD のストーブの下で羽釜の炊飯が進む。熱源は {@code farmersdelight:heat_sources} 経由。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fdStoveHeatsTheKama(GameTestHelper helper) {
        Block stove = fdBlock(helper, "stove");
        verify(helper, stove.defaultBlockState().is(DeviceTags.HEAT_SOURCES),
                "farmersdelight:stove is not in rice_to_meet_you heat_sources");

        helper.setBlock(DEVICE.below(), stove.defaultBlockState());
        lightStove(helper, DEVICE.below());
        helper.setBlock(DEVICE, ModBlocks.KAMA.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(DEVICE);
        BlockPos abs = helper.absolutePos(DEVICE);
        verify(helper, device.hasHeatSource(), "the FD stove below the kama was not detected as heat");

        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, items != null, "no item capability on kama");
        items.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("rice").asItem(), 2), false);
        IFluidHandler fluids = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, fluids != null, "no fluid capability on kama");
        int added = fluids.fill(new FluidStack(Fluids.WATER, DeviceBlockEntity.BUCKET_AMOUNT),
                IFluidHandler.FluidAction.EXECUTE);
        verify(helper, added == DeviceBlockEntity.BUCKET_AMOUNT,
                "the kama did not take a bucket of water: added=" + added);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            verify(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                            == ModItems.COOKED_RICE.get(),
                    "kama on the FD stove did not cook rice (water=" + device.waterAmount()
                            + ", heat=" + device.hasHeatSource()
                            + ", recipe=" + (device.currentRecipe() == null ? "none"
                                    : device.currentRecipe().result().getItem())
                            + ", progress=" + device.progress() + ")");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (b) FD のまな板で、和食MODの包丁（{@code c:tools/knife}）を使って切断レシピが進む。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void washokuKnifeCutsOnFdBoard(GameTestHelper helper) {
        Block board = fdBlock(helper, "cutting_board");
        Item cabbage = fdItem(helper, "cabbage");
        Item cabbageLeaf = fdItem(helper, "cabbage_leaf");
        verify(helper, new ItemStack(ModItems.KNIFE.get()).is(COMMON_KNIFE),
                "rice_to_meet_you:knife is not in #c:tools/knife");

        helper.setBlock(TABLE, board.defaultBlockState());
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        BlockHitResult hit = hitTop(abs);

        ItemStack cabbageStack = new ItemStack(cabbage);
        Player placing = mockPlayer(helper, cabbageStack, false);
        ItemInteractionResult placed = state.useItemOn(cabbageStack, helper.getLevel(), placing,
                InteractionHand.MAIN_HAND, hit);
        verify(helper, placed == ItemInteractionResult.SUCCESS
                        || placed == ItemInteractionResult.CONSUME,
                "the FD cutting board refused the cabbage: result=" + placed);

        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        Player cutter = mockPlayer(helper, knife, false);
        ItemInteractionResult result = state.useItemOn(knife, helper.getLevel(), cutter,
                InteractionHand.MAIN_HAND, hit);
        verify(helper, result == ItemInteractionResult.SUCCESS
                        || result == ItemInteractionResult.CONSUME,
                "the FD cutting board did not cut with the washoku knife: result=" + result);

        boolean leafDropped = helper.getEntities(EntityType.ITEM).stream()
                .anyMatch(e -> e.getItem().getItem() == cabbageLeaf);
        verify(helper, leafDropped,
                "no cabbage_leaf was cut on the FD board with the washoku knife; dropped="
                        + droppedItemNames(helper));
        helper.succeed();
    }

    /** (c) 逆向き: FD の包丁で和食MODの調理台の「切る」が進む。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fdKnifeCutsOnPrepTable(GameTestHelper helper) {
        Item fdKnife = fdItem(helper, "iron_knife");
        verify(helper, new ItemStack(fdKnife).is(PrepTags.KNIVES),
                "farmersdelight:iron_knife is not in rice_to_meet_you knives");

        for (BlockPos pos : TABLE_RUN) {
            helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, new ItemStack(fdKnife), 0.125D, 1.0D);
        place(helper, state, abs, new ItemStack(ModItems.RAW_TUNA.get()), 0.625D, 0.5D);

        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare, hit(abs, 0.625D))
                        == net.minecraft.world.InteractionResult.SUCCESS,
                "cut work did not start with the FD knife");
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), table);
        verify(helper, outcome.result() == WorkResult.COMPLETED,
                "cut work with the FD knife was discarded");

        List<ItemStack> fillets = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            ItemStack stack = entity.getItem();
            if (stack.is(ModItems.TUNA_AKAMI_FILLET.get()) || stack.is(ModItems.TUNA_TORO_FILLET.get())) {
                fillets.add(stack.copy());
            }
        }
        verify(helper, !fillets.isEmpty(),
                "the FD knife on the prep table produced no tuna fillet; dropped="
                        + droppedItemNames(helper));
        helper.succeed();
    }

    /** (d) FD のご飯で和食MODの酢飯が作れる（{@code sushi_mixing}、混ぜる作業）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fdCookedRiceMakesSushiRice(GameTestHelper helper) {
        Item fdRice = fdItem(helper, "cooked_rice");
        verify(helper, new ItemStack(fdRice).is(COOKED_RICE_TAG),
                "farmersdelight:cooked_rice is not in rice_to_meet_you cooked_rice");

        BlockPos pos = DEVICE;
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SUSHI_OKE.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, handler != null, "no item capability on sushi tub");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(fdRice, 1), false);
        handler.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.VINEGAR.get(), 1), false);
        verify(helper, device.currentRecipe() != null,
                "the sushi tub matched no sushi_mixing recipe for farmersdelight:cooked_rice");

        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, abs, DeviceKind.SUSHI_OKE.recipeTypeId(),
                device.currentMaterials(), HandWorkType.MIX);
        var completed = WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), device);
        verify(helper, completed.result() == WorkResult.COMPLETED, "mix did not complete");
        ItemStack result = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        verify(helper, result.getItem() == ModItems.SUSHI_RICE.get(),
                "farmersdelight:cooked_rice did not become sushi rice: result=" + result);
        helper.succeed();
    }

    /**
     * (e) Candlelight の机の上でも器を操作できる。天板は {@code table_surfaces} タグ経由で、
     * 机への右クリックが真上の器へ渡る（搭乗者の机ごとに実装を足さない形）。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void candlelightTableForwardsToVesselAbove(GameTestHelper helper) {
        Block table = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("candlelight", "table"));
        verify(helper, table != Blocks.AIR,
                "candlelight:table is not registered (is Candlelight loaded?)");
        verify(helper, table.defaultBlockState().is(TableSurface.TABLE_SURFACES),
                "candlelight:table is not in rice_to_meet_you table_surfaces");

        helper.setBlock(TABLE, table.defaultBlockState());
        helper.setBlock(TABLE.above(), ModBlocks.PLATE.get().defaultBlockState());

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALT_ONIGIRI.get()), false);
        PlayerInteractEvent.RightClickBlock served = rightClick(helper, serving, TABLE);
        verify(helper, served.isCanceled(),
                "the candlelight table did not take the right click for the vessel above");
        verify(helper, served.getCancellationResult() == net.minecraft.world.InteractionResult.SUCCESS,
                "the candlelight table reported something other than a success");
        VesselBlockEntity vessel = helper.getBlockEntity(TABLE.above());
        verify(helper, vessel != null && vessel.contents().count() == 1,
                "the dish did not reach the vessel above the candlelight table");
        verify(helper, serving.getMainHandItem().isEmpty(), "the forwarded dish stayed in the hand");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        PlayerInteractEvent.RightClickBlock eaten = rightClick(helper, eater, TABLE);
        verify(helper, eaten.isCanceled(),
                "the candlelight table did not forward an empty hand to the vessel above");
        verify(helper, vessel.contents().isEmpty(), "the dish on the vessel above was not eaten");
        verify(helper, helper.getBlockState(TABLE.above()).is(ModBlocks.PLATE.get()),
                "the empty vessel should remain on the table after eating");
        helper.succeed();
    }

    private static PlayerInteractEvent.RightClickBlock rightClick(GameTestHelper helper, Player player,
                                                                  BlockPos localPos) {
        BlockPos absolute = helper.absolutePos(localPos);
        BlockHitResult hit = new BlockHitResult(
                new Vec3(absolute.getX() + 0.5D, absolute.getY() + 1.0D, absolute.getZ() + 0.5D),
                Direction.UP, absolute, false);
        PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(player,
                InteractionHand.MAIN_HAND, absolute, hit);
        event.setUseBlock(TriState.DEFAULT);
        return NeoForge.EVENT_BUS.post(event);
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static Block fdBlock(GameTestHelper helper, String path) {
        Block block = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("farmersdelight", path));
        verify(helper, block != Blocks.AIR,
                "farmersdelight:" + path + " is not registered (is Farmer's Delight loaded?)");
        return block;
    }

    private static Item fdItem(GameTestHelper helper, String path) {
        Item item = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("farmersdelight", path));
        verify(helper, item != Items.AIR,
                "farmersdelight:" + path + " is not registered (is Farmer's Delight loaded?)");
        return item;
    }

    private static void lightStove(GameTestHelper helper, BlockPos pos) {
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = helper.getBlockState(pos);
        ItemStack flint = new ItemStack(Items.FLINT_AND_STEEL);
        Player player = mockPlayer(helper, flint, false);
        state.useItemOn(flint, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitTop(abs));
    }

    private static String droppedItemNames(GameTestHelper helper) {
        List<String> names = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            names.add(String.valueOf(BuiltInRegistries.ITEM.getKey(entity.getItem().getItem())));
        }
        return names.toString();
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, ItemStack stack,
                              double z, double y) {
        Player player = mockPlayer(helper, stack, true);
        verify(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS, "material was not placed");
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitTop(BlockPos abs) {
        return new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5D, 0), Direction.UP, abs, false);
    }

    private static BlockHitResult hit(BlockPos pos, double z) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
