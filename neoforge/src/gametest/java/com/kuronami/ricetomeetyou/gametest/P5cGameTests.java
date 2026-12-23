package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P4eDishes;
import com.kuronami.ricetomeetyou.dish.P5cDishes;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipes;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselContents;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

/** 0.5 P5-C: 緑茶・ほうじ茶・玄米茶・甘酒と、茶漬けの緑茶差し替えの受入。 */
@GameTestHolder("rice_to_meet_you")
public class P5cGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    private static final List<String> NEW_ITEMS = List.of("rolled_tea_leaves", "sencha_leaves",
            "hojicha_leaves", "roasted_rice", "sake_lees", "green_tea", "hojicha", "genmaicha", "amazake");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP5cItemsAreRegistered(GameTestHelper helper) {
        for (String path : NEW_ITEMS) {
            check(helper, net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(rl(path)),
                    "missing item: " + path);
        }
        helper.succeed();
    }

    /** (a) 蒸した茶葉を揉んで揉んだ茶葉にし、干し籠で緑茶葉にする。抹茶の道はそのまま。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void rollingThenDryingMakesSenchaLeaves(GameTestHelper helper) {
        GripRecipe roll = gripRecipe(helper, "grip/rolled_tea_leaves");
        check(helper, roll != null, "grip/rolled_tea_leaves is missing");
        check(helper, roll.matches(new ItemStack(ModItems.STEAMED_TEA.get()), ItemStack.EMPTY),
                "steamed tea does not match the rolling recipe");
        ItemStack rolled = GripRecipes.create(roll, Quality.SUPERB);
        check(helper, rolled.getItem() == ModItems.ROLLED_TEA_LEAVES.get(), "rolling did not make rolled tea leaves");
        check(helper, ModDataComponents.getQuality(rolled) == Quality.SUPERB,
                "rolled tea leaves did not carry the grip quality");

        DeviceRecipe dry = deviceRecipe(helper, "drying/sencha_leaves");
        check(helper, dry.result().getItem() == ModItems.SENCHA_LEAVES.get(), "drying has no sencha leaves");
        check(helper, dry.ingredients().get(0).test(new ItemStack(ModItems.ROLLED_TEA_LEAVES.get())),
                "drying does not take rolled tea leaves");

        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.DRYING_BASKET.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.ROLLED_TEA_LEAVES.get()), false);
        openSky(helper, abs);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.SENCHA_LEAVES.get(),
                    "the drying basket did not make sencha leaves");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }

        DeviceRecipe matcha = deviceRecipe(helper, "drying/tea_leaves");
        check(helper, matcha.ingredients().get(0).test(new ItemStack(ModItems.STEAMED_TEA.get()))
                && matcha.result().getItem() == ModItems.DRIED_TEA_LEAVES.get(),
                "the matcha drying path was changed");
        helper.succeed();
    }

    /** 鍋で緑茶葉と米を返して炒る（チェックあり、出来を引き継ぐ）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void panRoastsHojichaLeavesAndRice(GameTestHelper helper) {
        roast(helper, new ItemStack(ModItems.SENCHA_LEAVES.get()), ModItems.HOJICHA_LEAVES.get(),
                "pan/hojicha_leaves");
        roast(helper, new ItemStack(GametestItems.RICE.get()), ModItems.ROASTED_RICE.get(), "pan/roasted_rice");
        roast(helper, new ItemStack(ModItems.DRIED_SOYBEAN.get()), ModItems.ROASTED_SOYBEAN.get(),
                "pan/roasted_soybean");

        DeviceRecipe hojicha = deviceRecipe(helper, "pan/hojicha_leaves");
        check(helper, hojicha.requiresHandWork() && hojicha.resultCarriesQuality(),
                "roasting hojicha must have a check and carry quality");
        helper.succeed();
    }

    /** (b) 茶碗の上の組み立てで茶3品が出来て、チェックの出来を引き継ぐ。甘酒は茶碗では組み上がらない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void teaAndAmazakeAssembleOnTheChawan(GameTestHelper helper) {
        assembled(helper, List.of(quality(new ItemStack(ModItems.SENCHA_LEAVES.get()), Quality.SUPERB),
                new ItemStack(ModItems.HOT_WATER.get())), P5cDishes.GREEN_TEA, Quality.SUPERB);
        assembled(helper, List.of(quality(new ItemStack(ModItems.HOJICHA_LEAVES.get()), Quality.FINE),
                new ItemStack(ModItems.HOT_WATER.get())), P5cDishes.HOJICHA, Quality.FINE);
        assembled(helper, List.of(quality(new ItemStack(ModItems.SENCHA_LEAVES.get()), Quality.SUPERB),
                quality(new ItemStack(ModItems.ROASTED_RICE.get()), Quality.FINE),
                new ItemStack(ModItems.HOT_WATER.get())), P5cDishes.GENMAICHA, Quality.FINE);
        VesselContents rejectedSakeLees = new VesselContents(VesselCatalog.CHAWAN);
        check(helper, !rejectedSakeLees.place(0.2F, 0.2F, new ItemStack(ModItems.SAKE_LEES.get())),
                "the chawan accepted sake lees");
        VesselContents rejectedSugar = new VesselContents(VesselCatalog.CHAWAN);
        check(helper, !rejectedSugar.place(0.2F, 0.2F, new ItemStack(net.minecraft.world.item.Items.SUGAR)),
                "the chawan accepted sugar");
        check(helper, BowlAssembly.match("chawan", List.of(new ItemStack(ModItems.SAKE_LEES.get()),
                new ItemStack(net.minecraft.world.item.Items.SUGAR))) == null,
                "amazake still assembles on the chawan without a check");
        helper.succeed();
    }

    /** 甘酒は味噌汁と同じく鍋で酒粕と砂糖を混ぜて作り、混ぜるチェックの出来が付く。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void amazakeIsMixedInThePot(GameTestHelper helper) {
        DeviceRecipe recipe = deviceRecipe(helper, "pot/amazake");
        check(helper, recipe.requiresHandWork() && recipe.resultCarriesQuality(),
                "amazake must have a mixing check and carry its quality");
        check(helper, recipe.result().getItem() == ModItems.AMAZAKE.get(), "pot/amazake has the wrong result");

        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SAKE_LEES.get()), false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_B,
                new ItemStack(net.minecraft.world.item.Items.SUGAR), false);
        UUID worker = UUID.randomUUID();
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, device.startHandWork(worker), "the pot did not start mixing amazake");
            WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.GREAT), device);
            tick(device, 60);
            ItemStack made = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, made.getItem() == ModItems.AMAZAKE.get(), "the pot made " + made + " instead of amazake");
            check(helper, ModDataComponents.getQuality(made) == Quality.SUPERB,
                    "amazake did not carry the mixing quality: " + ModDataComponents.getQuality(made));
        } finally {
            WorkRecordManager.discard(worker, abs);
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    /** (c) 日本酒を作ると酒粕が副産物で出て、日本酒の出力は変わらない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakeStillComesOutAndLeavesSakeLees(GameTestHelper helper) {
        DeviceRecipe recipe = deviceRecipe(helper, "fermentation/sake");
        check(helper, recipe.result().getItem() == ModItems.SAKE.get(), "sake output was changed");
        check(helper, recipe.byproduct().getItem() == ModItems.SAKE_LEES.get(), "sake has no sake lees byproduct");

        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(POS);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, "no item capability on the shikomi barrel");
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 2), false);
        check(helper, device.fillFromBucket(), "water did not enter the shikomi barrel");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            UUID worker = UUID.randomUUID();
            check(helper, device.startHandWork(worker), "paddle work did not start");
            WorkRecordManager.Outcome outcome = WorkRecordManager.complete(worker,
                    Vec3.atCenterOf(abs), abs, List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), device);
            check(helper, outcome.result() == WorkResult.COMPLETED, "sake fermentation was discarded");
            for (int i = 0; i < 100; i++) {
                device.serverTick();
            }
            ItemStack sake = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, sake.getItem() == ModItems.SAKE.get(), "the barrel made no sake");
            check(helper, sake.getCount() == 1, "the sake output count changed");
            check(helper, ModDataComponents.getQuality(sake) == Quality.FINE, "sake lost its paddle quality");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        int lees = 0;
        for (ItemEntity drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.SAKE_LEES.get()) {
                lees++;
            }
        }
        check(helper, lees == 1, "fermenting sake did not drop one sake lees: " + lees);
        helper.succeed();
    }

    /** (d) 茶漬け2品は緑茶で作れ、茶葉では作れない。ID・器・手の型は据え置き。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chazukeNeedsGreenTeaNotTeaLeaves(GameTestHelper helper) {
        check(helper, P4eDishes.SALMON_CHAZUKE.vessel().equals("chawan")
                && P4eDishes.SALMON_CHAZUKE.workType() == com.kuronami.ricetomeetyou.work.HandWorkType.MIX,
                "salmon chazuke vessel or work type changed");
        check(helper, P4eDishes.SALMON_CHAZUKE.ingredients().contains("rice_to_meet_you:green_tea")
                && !P4eDishes.SALMON_CHAZUKE.ingredients().contains("rice_to_meet_you:tea_leaves"),
                "salmon chazuke does not use green tea");
        check(helper, P4eDishes.MENTAIKO_CHAZUKE.ingredients().contains("rice_to_meet_you:green_tea")
                && !P4eDishes.MENTAIKO_CHAZUKE.ingredients().contains("rice_to_meet_you:tea_leaves"),
                "mentaiko chazuke does not use green tea");

        assembled(helper, List.of(new ItemStack(ModItems.COOKED_RICE.get()),
                new ItemStack(ModItems.GRILLED_SALMON.get()), new ItemStack(ModItems.GREEN_TEA.get())),
                P4eDishes.SALMON_CHAZUKE, Quality.REGULAR);
        assembled(helper, List.of(new ItemStack(ModItems.COOKED_RICE.get()),
                new ItemStack(ModItems.MENTAIKO.get()), new ItemStack(ModItems.GREEN_TEA.get())),
                P4eDishes.MENTAIKO_CHAZUKE, Quality.REGULAR);

        VesselContents wrong = new VesselContents(VesselCatalog.CHAWAN);
        check(helper, wrong.place(0.2F, 0.2F, new ItemStack(ModItems.COOKED_RICE.get())),
                "the chawan refused cooked rice");
        check(helper, wrong.place(0.7F, 0.2F, new ItemStack(ModItems.GRILLED_SALMON.get())),
                "the chawan refused grilled salmon");
        check(helper, !wrong.place(0.2F, 0.7F,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("tea").asItem())),
                "the chawan accepted tea leaves");
        check(helper, wrong.count() == 2, "the refused tea leaves changed the placed parts");
        check(helper, BowlAssembly.match("chawan", wrong.placedItems()) == null,
                "tea leaves still make chazuke");
        helper.succeed();
    }

    private static void assembled(GameTestHelper helper, List<ItemStack> parts, FixedDish dish, Quality quality) {
        VesselContents contents = contents(helper, parts, dish.id());
        FixedDish matched = BowlAssembly.match("chawan", contents.placedItems());
        check(helper, matched != null && matched.id().equals(dish.id()), "the parts do not match " + dish.id());
        ItemStack result = BowlAssembly.assemble(matched, contents.placedItems());
        check(helper, result.getItem() == item(dish.id()), "the chawan made the wrong dish for " + dish.id());
        check(helper, ModDataComponents.getQuality(result) == quality,
                dish.id() + " lost its quality: " + ModDataComponents.getQuality(result));
    }

    private static VesselContents contents(GameTestHelper helper, List<ItemStack> parts, String label) {
        VesselContents contents = new VesselContents(VesselCatalog.CHAWAN);
        for (int i = 0; i < parts.size(); i++) {
            int column = i % 2;
            int row = i / 2;
            float u = (column + 0.4F) / 2;
            float v = (row + 0.4F) / 2;
            check(helper, contents.place(u, v, parts.get(i)), "the chawan refused part " + i + " of " + label);
        }
        return contents;
    }

    private static VesselBlockEntity placeOnChawan(GameTestHelper helper, List<ItemStack> parts) {
        helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        helper.setBlock(POS, ModBlocks.CHAWAN.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        for (int i = 0; i < parts.size(); i++) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack held = parts.get(i).copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
            float u = (i % 2 == 0) ? 0.2F : 0.7F;
            float v = (i < 2) ? 0.2F : 0.7F;
            BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + u, abs.getY() + 1.0D, abs.getZ() + v),
                    Direction.UP, abs, false);
            check(helper, helper.getBlockState(POS).useItemOn(held, helper.getLevel(), player,
                    InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                    "the chawan refused part " + i + ": " + held.getItem());
        }
        return helper.getBlockEntity(POS);
    }

    private static void roast(GameTestHelper helper, ItemStack input, Item result, String recipeId) {
        DeviceRecipe recipe = deviceRecipe(helper, recipeId);
        check(helper, recipe.result().getItem() == result, recipeId + " has the wrong result");
        check(helper, recipe.ingredients().get(0).test(input), recipeId + " does not take " + input.getItem());
        BlockPos abs = helper.absolutePos(POS);
        helper.getLevel().destroyBlock(abs, false);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.PAN.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, quality(input, Quality.FINE), false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        Player player = nearPlayer(helper, abs);
        check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                "the pan did not start turning " + input.getItem());
        check(helper, device.completeHoldWork(player.getUUID(), player.position()),
                "turning " + input.getItem() + " did not finish");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 30);
            ItemStack out = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, out.getItem() == result, "the pan did not roast " + result);
            check(helper, ModDataComponents.getQuality(out) != null,
                    "roasted item did not carry the turn quality");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    private static void openSky(GameTestHelper helper, BlockPos abs) {
        for (BlockPos up = abs.above(); up.getY() < helper.getLevel().getMaxBuildHeight(); up = up.above()) {
            if (!helper.getLevel().getBlockState(up).isAir()) {
                helper.getLevel().setBlock(up, Blocks.AIR.defaultBlockState(), 3);
            }
            if (up.getY() > abs.getY() + 8) {
                break;
            }
        }
    }

    private static Item item(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static ItemStack quality(ItemStack stack, Quality quality) {
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static DeviceBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static IItemHandler handler(GameTestHelper helper, BlockPos abs) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, "no item capability on the device");
        return items;
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        check(helper, found.isPresent(), "missing device recipe: " + path);
        return (DeviceRecipe) found.orElseThrow().value();
    }

    private static GripRecipe gripRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        return found.isPresent() && found.get().value() instanceof GripRecipe grip ? grip : null;
    }

    private static Player nearPlayer(GameTestHelper helper, BlockPos abs) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(abs));
        return player;
    }

    private static InteractionResult rightClick(GameTestHelper helper, BlockPos abs, Player player) {
        return helper.getLevel().getBlockState(abs).useWithoutItem(helper.getLevel(), player,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD, path);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
