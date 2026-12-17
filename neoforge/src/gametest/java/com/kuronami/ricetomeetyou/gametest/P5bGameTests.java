package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.FixedDish;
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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 0.5 P5-2: 中間品・甘味11品・三方の受入。 */
@GameTestHolder("rice_to_meet_you")
public class P5bGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    private static final List<String> NEW_ITEMS = List.of("koshi_an", "white_adzuki", "white_an", "kinako",
            "yaki_mochi", "isobe_yaki", "zouni", "mitarashi_dango", "kinako_dango", "an_dango",
            "matcha_dango", "tsukimi_dango", "ohagi", "zenzai", "sanpou");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP5bItemsAreRegistered(GameTestHelper helper) {
        for (String path : NEW_ITEMS) {
            check(helper, net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(rl(path)),
                    "missing item: " + path);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void intermediateRecipesAreRegistered(GameTestHelper helper) {
        DeviceRecipe whiteAn = byKey(helper, "pot/white_an");
        check(helper, whiteAn.result().getItem() == ModItems.WHITE_AN.get(), "pot/white_an has no white an");
        check(helper, whiteAn.ingredients().get(0).test(new ItemStack(ModItems.WHITE_ADZUKI.get())),
                "pot/white_an does not take white adzuki");
        DeviceRecipe kinako = byKey(helper, "grinding/kinako");
        check(helper, kinako.result().getItem() == ModItems.KINAKO.get(), "grinding/kinako has no kinako");
        check(helper, !kinako.requiresHandWork(), "grinding kinako must not need a skill check");
        check(helper, gripRecipe(helper, "grip/koshi_an") != null, "grip/koshi_an is missing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void koshiAnIsStrainedFromRedBeanPaste(GameTestHelper helper) {
        GripRecipe recipe = gripRecipe(helper, "grip/koshi_an");
        check(helper, recipe != null, "grip/koshi_an is missing");
        check(helper, recipe.matches(new ItemStack(ModItems.ADZUKI_PASTE.get()), ItemStack.EMPTY),
                "a red bean paste does not match the straining recipe");
        check(helper, resultOf(recipe, Quality.SUPERB).getItem() == ModItems.KOSHI_AN.get(),
                "straining did not produce koshi an");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void whiteAnIsSimmeredInThePot(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.WHITE_ADZUKI.get()), false);
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(Items.SUGAR), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 60);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.WHITE_AN.get(),
                    "the pot did not simmer white an");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kinakoIsGroundFromRoastedSoybeans(GameTestHelper helper) {
        check(helper, millOutput(helper, new BlockPos(1, 2, 1), new ItemStack(ModItems.ROASTED_SOYBEAN.get()))
                == ModItems.KINAKO.get(), "the stone mill did not grind kinako from roasted soybeans");
        helper.succeed();
    }

    /** きな粉を足しても、乾燥大豆はこれまでどおり大豆油（揚げ物の油）になる。同じ入力のレシピが2つあると片方しか選ばれない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void driedSoybeansStillGrindIntoSoybeanOil(GameTestHelper helper) {
        // 大豆油は手の作業が要るので、時間を進めるのではなく、石臼が選ぶレシピを見る。
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.DRIED_SOYBEAN.get()), false);
        var recipe = device.currentRecipe();
        check(helper, recipe != null && recipe.result().getItem() == ModItems.SOYBEAN_OIL.get(),
                "dried soybeans no longer grind into soybean oil");
        helper.succeed();
    }

    private static net.minecraft.world.item.Item millOutput(GameTestHelper helper, BlockPos pos, ItemStack input) {
        BlockPos abs = helper.absolutePos(pos);
        DeviceBlockEntity device = place(helper, pos, ModBlocks.STONE_MILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, input, false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 30);
            return device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem();
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void whiteAdzukiIsInTheAdzukiLootTable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, com.kuronami.ricetomeetyou.world.ModCrops.BLOCKS.get("adzuki").get()
                .defaultBlockState().setValue(BlockStateProperties.AGE_3, 3));
        BlockState state = level.getBlockState(helper.absolutePos(pos));
        LootTable table = level.getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, rl("blocks/adzuki_crop")));
        check(helper, table != LootTable.EMPTY, "the adzuki crop loot table is not loaded");
        boolean dropped = false;
        for (int i = 0; i < 400 && !dropped; i++) {
            for (ItemStack stack : table.getRandomItems(lootParams(helper, level, pos, state))) {
                if (stack.is(ModItems.WHITE_ADZUKI.get())) {
                    dropped = true;
                }
            }
        }
        check(helper, dropped, "harvesting adzuki never dropped a white adzuki");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grilledMochiIsTurnedOnTheGrill(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.GRILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                quality(new ItemStack(ModItems.MOCHI.get()), Quality.FINE), false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        Player player = nearPlayer(helper, abs);
        check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                "the grill did not start turning the mochi");
        check(helper, device.completeHoldWork(player.getUUID(), player.position()), "turning the mochi did not finish");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 30);
            ItemStack grilled = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, grilled.getItem() == ModItems.YAKI_MOCHI.get(), "the grill did not make grilled mochi");
            check(helper, ModDataComponents.getQuality(grilled) != null,
                    "grilled mochi did not carry the turn-work quality");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dangoDishesAreGrippedWithAWorkCheck(GameTestHelper helper) {
        String[] ids = {"grip/mitarashi_dango", "grip/kinako_dango", "grip/an_dango",
                "grip/matcha_dango", "grip/tsukimi_dango"};
        Item[] results = {ModItems.MITARASHI_DANGO.get(), ModItems.KINAKO_DANGO.get(),
                ModItems.AN_DANGO.get(), ModItems.MATCHA_DANGO.get(), ModItems.TSUKIMI_DANGO.get()};
        ItemStack[] seconds = {new ItemStack(ModItems.SAUCE.get()), new ItemStack(ModItems.KINAKO.get()),
                new ItemStack(ModItems.ADZUKI_PASTE.get()), new ItemStack(ModItems.MATCHA_POWDER.get()),
                ItemStack.EMPTY};
        for (int i = 0; i < ids.length; i++) {
            GripRecipe recipe = gripRecipe(helper, ids[i]);
            check(helper, recipe != null, "missing grip recipe: " + ids[i]);
            check(helper, recipe.matches(new ItemStack(ModItems.DANGO.get(), 3), seconds[i]),
                    "three dango do not match " + ids[i]);
            check(helper, resultOf(recipe, Quality.SUPERB).getItem() == results[i],
                    ids[i] + " did not make the right dango dish");
            check(helper, ModDataComponents.getQuality(resultOf(recipe, Quality.SUPERB)) == Quality.SUPERB,
                    ids[i] + " did not carry the grip quality");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ohagiIsGrippedFromRiceAndAn(GameTestHelper helper) {
        GripRecipe recipe = gripRecipe(helper, "grip/ohagi");
        check(helper, recipe != null, "grip/ohagi is missing");
        check(helper, recipe.matches(new ItemStack(ModItems.STEAMED_GLUTINOUS_RICE.get()),
                new ItemStack(ModItems.ADZUKI_PASTE.get())), "ohagi recipe does not take rice and an");
        check(helper, resultOf(recipe, Quality.SUPERB).getItem() == ModItems.OHAGI.get(),
                "the ohagi recipe did not make ohagi");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plateAndChawanDishesPassThroughTheAssemblyPath(GameTestHelper helper) {
        ItemStack mochi = assemble(helper, VesselCatalog.PLATE,
                List.of(quality(new ItemStack(ModItems.MOCHI.get()), Quality.SUPERB)),
                "rice_to_meet_you:mochi");
        check(helper, ModDataComponents.getQuality(mochi) == Quality.SUPERB, "mochi dish lost its quality");

        ItemStack isobe = assemble(helper, VesselCatalog.PLATE,
                List.of(quality(new ItemStack(ModItems.YAKI_MOCHI.get()), Quality.FINE),
                        new ItemStack(ModItems.SOY_SAUCE.get()), new ItemStack(ModItems.NORI.get())),
                "rice_to_meet_you:isobe_yaki");
        check(helper, ModDataComponents.getQuality(isobe) == Quality.FINE, "isobe yaki lost its quality");

        ItemStack zouni = assemble(helper, VesselCatalog.CHAWAN,
                List.of(quality(new ItemStack(ModItems.MOCHI.get()), Quality.SUPERB),
                        new ItemStack(ModItems.DASHI.get()),
                        new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("scallion").asItem())),
                "rice_to_meet_you:zouni");
        check(helper, ModDataComponents.getQuality(zouni) == Quality.SUPERB,
                "pounded mochi quality did not flow into zouni");

        ItemStack zenzai = assemble(helper, VesselCatalog.CHAWAN,
                List.of(quality(new ItemStack(ModItems.YAKI_MOCHI.get()), Quality.FINE),
                        new ItemStack(ModItems.ADZUKI_PASTE.get()), new ItemStack(ModItems.HOT_WATER.get())),
                "rice_to_meet_you:zenzai");
        check(helper, ModDataComponents.getQuality(zenzai) == Quality.FINE, "zenzai lost its quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sanpouStacksFifteenAndReturnsTheTray(GameTestHelper helper) {
        check(helper, VesselCatalog.SANPOU.capacity() == 15, "sanpou must hold fifteen dango");
        check(helper, VesselCatalog.SANPOU.tiers().equals(List.of(9, 4, 2)), "sanpou tiers must be 9, 4, 2");
        float[] bottom = VesselCatalog.SANPOU.stackCell(0);
        float[] middle = VesselCatalog.SANPOU.stackCell(9);
        float[] top = VesselCatalog.SANPOU.stackCell(13);
        check(helper, middle[2] > bottom[2] && top[2] > middle[2], "sanpou tiers must rise");
        // 描く側が器の盛る高さを足すので、最下段の持ち上げは 0（ここに serveY を含めると団子が浮く）。
        check(helper, bottom[2] == 0.0F, "the bottom tier must sit on the tray, not above it");

        helper.setBlock(POS, ModBlocks.SANPOU.get().defaultBlockState());
        BlockState state = helper.getBlockState(POS);
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        for (int i = 0; i < 15; i++) {
            Player player = mockPlayer(helper, new ItemStack(ModItems.TSUKIMI_DANGO.get()));
            check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                    player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), 0.5F, 0.5F))
                    == ItemInteractionResult.SUCCESS, "sanpou refused a dango within capacity");
        }
        check(helper, vessel.contents().count() == 15, "sanpou did not fill to fifteen");
        check(helper, vessel.contents().cellsForPersistence().containsKey(14), "the top tier was not filled");

        Player extra = mockPlayer(helper, new ItemStack(ModItems.TSUKIMI_DANGO.get()));
        check(helper, state.useItemOn(extra.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                extra, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), 0.5F, 0.5F))
                == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "sanpou accepted a sixteenth dango");

        Player foreign = mockPlayer(helper, new ItemStack(ModItems.DANGO.get()));
        check(helper, state.useItemOn(foreign.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                foreign, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), 0.5F, 0.5F))
                == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "sanpou accepted a plain dango");
        check(helper, vessel.contents().count() == 15, "a refused placement changed the contents");

        Player eater = mockPlayer(helper, ItemStack.EMPTY);
        for (int i = 0; i < 15; i++) {
            check(helper, state.useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(POS), 0.5F, 0.5F)) == InteractionResult.SUCCESS,
                    "sanpou refused to serve a dango");
            if (i < 14) {
                check(helper, vessel.contents().count() == 14 - i, "top dango was not removed first");
                check(helper, !vessel.contents().cellsForPersistence().containsKey(14 - i),
                        "the top cell was not removed");
            }
        }
        check(helper, vessel.contents().isEmpty(), "sanpou is not empty after eating everything");
        check(helper, helper.getBlockState(POS).is(ModBlocks.SANPOU.get()), "the empty sanpou was removed");
        helper.succeed();
    }

    private static ItemStack assemble(GameTestHelper helper,
                                      com.kuronami.ricetomeetyou.serving.VesselDefinition definition,
                                      List<ItemStack> parts, String dishId) {
        VesselContents contents = new VesselContents(definition);
        for (int i = 0; i < parts.size(); i++) {
            int column = i % definition.columns();
            int row = i / definition.columns();
            float u = (column + 0.4F) / definition.columns();
            float v = (row + 0.4F) / definition.rows();
            boolean placed = contents.place(u, v, parts.get(i));
            check(helper, placed, "the vessel refused part " + i + " of " + dishId + ": "
                    + definition.id() + " cap=" + definition.capacity() + " cell="
                    + definition.grid().cellFor(u, v) + " keys=" + contents.cellsForPersistence().keySet());
        }
        FixedDish dish = BowlAssembly.match(definition.id(), contents.placedItems());
        check(helper, dish != null && dish.id().equals(dishId), "parts did not assemble into " + dishId);
        return BowlAssembly.assemble(dish, contents.placedItems());
    }

    private static ItemStack resultOf(GripRecipe recipe, Quality quality) {
        return GripRecipes.create(recipe, quality);
    }

    private static GripRecipe gripRecipe(GameTestHelper helper, String path) {
        var found = helper.getLevel().getRecipeManager().byKey(rl(path));
        return found.isPresent() && found.get().value() instanceof GripRecipe grip ? grip : null;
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

    private static DeviceRecipe byKey(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(rl(path)).orElseThrow().value();
    }

    private static LootParams lootParams(GameTestHelper helper, ServerLevel level, BlockPos pos,
                                         BlockState state) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        return new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(pos)))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.IRON_PICKAXE))
                .create(LootContextParamSets.BLOCK);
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

    private static Player mockPlayer(GameTestHelper helper, ItemStack held) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static BlockHitResult hitAt(BlockPos pos, float u, float v) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) u, pos.getY() + 1.0D, pos.getZ() + (double) v),
                Direction.UP, pos, false);
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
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
