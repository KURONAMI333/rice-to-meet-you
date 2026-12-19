package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.KaisendonNaming;
import com.kuronami.ricetomeetyou.dish.P4eDishes;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P4-E: 握る・切る・混ぜるの族。中間品のレシピ・手作業・器に盛って食べるまで。 */
@GameTestHolder("rice_to_meet_you")
public class P4eGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final BlockPos PREP = new BlockPos(1, 1, 1);

    private static final List<String> GRIP_RECIPES = List.of(
            "tunamayo_onigiri", "mentaiko_onigiri", "kombu_onigiri", "okaka_onigiri",
            "shigure_onigiri", "futomaki");

    private static final List<String> PREP_RECIPES = List.of(
            "futomaki_base_1", "futomaki_base_2", "futomaki_base_3",
            "chicken_and_onion", "tonjiru_vegetables");

    private static final List<String> DEVICE_RECIPES = List.of(
            "pot/beef_shigureni", "pot/oyako_toji", "pot/katsu_toji", "pot/miso_soup",
            "pot/tonjiru", "grill/yaki_onigiri");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP4eRecipesLoad(GameTestHelper helper) {
        for (String path : GRIP_RECIPES) {
            var found = helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "grip/" + path));
            check(helper, found.isPresent(), "grip recipe is missing: " + path);
            check(helper, ((GripRecipe) found.orElseThrow().value()).result().getItem() != Items.AIR,
                    "grip recipe has no result: " + path);
        }
        for (String path : PREP_RECIPES) {
            var found = helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path));
            check(helper, found.isPresent(), "prep table recipe is missing: " + path);
            PrepTableRecipe recipe = (PrepTableRecipe) found.orElseThrow().value();
            check(helper, recipe.result().getItem() != Items.AIR, "prep recipe has no result: " + path);
        }
        for (String path : DEVICE_RECIPES) {
            DeviceRecipe recipe = deviceRecipe(helper, path);
            check(helper, recipe.requiresHandWork(), path + " has no hand work");
            check(helper, recipe.resultCarriesQuality(), path + " does not carry quality");
            check(helper, recipe.result().getItem() != Items.AIR, path + " has no result");
        }
        check(helper, P4eDishes.ALL.size() == 15, "P4-E must register exactly 15 dishes");
        for (FixedDish dish : P4eDishes.ALL) {
            check(helper, DishCatalog.FIXED.contains(dish), dish.id() + " was not registered");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gripRecipesMakeOnigiriAndFutomaki(GameTestHelper helper) {
        grip(helper, ModItems.COOKED_RICE.get(), ModItems.TUNA_MAYO.get(),
                ModItems.TUNAMAYO_ONIGIRI.get(), ItemStack.EMPTY);
        grip(helper, ModItems.COOKED_RICE.get(), ModItems.MENTAIKO.get(),
                ModItems.MENTAIKO_ONIGIRI.get(), ItemStack.EMPTY);
        grip(helper, ModItems.COOKED_RICE.get(), ModItems.KOMBU_TSUKUDANI.get(),
                ModItems.KOMBU_ONIGIRI.get(), ItemStack.EMPTY);
        grip(helper, ModItems.COOKED_RICE.get(), ModItems.KATSUOBUSHI.get(),
                ModItems.OKAKA_ONIGIRI.get(), ItemStack.EMPTY);
        grip(helper, ModItems.COOKED_RICE.get(), ModItems.BEEF_SHIGURENI.get(),
                ModItems.SHIGURE_ONIGIRI.get(), ItemStack.EMPTY);
        ItemStack made = grip(helper, ModItems.FUTOMAKI_BASE_3.get(),
                ModCrops.produce("scallion").asItem(), ModItems.FUTOMAKI.get(),
                new ItemStack(ModItems.MAKISU.get()));
        check(helper, ModDataComponents.getQuality(made) == Quality.FINE, "futomaki lost its quality");
        check(helper, GripRecipes.find(helper.getLevel(), new ItemStack(ModItems.FUTOMAKI_BASE_3.get()),
                new ItemStack(ModCrops.produce("scallion").asItem())) == null,
                "futomaki was made without the makisu");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void futomakiBuildsInOrderAndCannotSkip(GameTestHelper helper) {
        prep(helper, ModItems.MAKI_BASE.get(), ModItems.TAMAGOYAKI.get(), ModItems.FUTOMAKI_BASE_1.get());
        // えび天は料理だが prep_second_dishes により2つ目の材料として置ける。
        prep(helper, ModItems.FUTOMAKI_BASE_1.get(), ModItems.SHRIMP_TEMPURA.get(), ModItems.FUTOMAKI_BASE_2.get());
        prep(helper, ModItems.FUTOMAKI_BASE_2.get(), ModItems.KABAYAKI.get(), ModItems.FUTOMAKI_BASE_3.get());
        prepRecipe(helper, "futomaki_base_2", ModItems.MAKI_BASE.get(),
                ModItems.SHRIMP_TEMPURA.get(), null);
        prepRecipe(helper, "futomaki_base_3", ModItems.FUTOMAKI_BASE_1.get(),
                ModItems.KABAYAKI.get(), null);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otherIntermediatesAreChoppedOnThePrepTable(GameTestHelper helper) {
        prep(helper, Items.CHICKEN, ModCrops.produce("onion").asItem(), ModItems.CHICKEN_AND_ONION.get());
        prep(helper, ModCrops.produce("daikon").asItem(), Items.CARROT, ModItems.TONJIRU_VEGETABLES.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potAndGrillWorkCarriesQuality(GameTestHelper helper) {
        device(helper, ModBlocks.POT.get(), true, 0, ModItems.SIMMERED_BEEF.get(),
                ModCrops.produce("ginger").asItem(), null, ModItems.BEEF_SHIGURENI.get());
        device(helper, ModBlocks.POT.get(), true, 0, ModItems.CHICKEN_AND_ONION.get(), Items.EGG,
                ModItems.TSUYU.get(), ModItems.OYAKO_TOJI.get());
        device(helper, ModBlocks.POT.get(), true, 0, ModItems.FRIED_TONKATSU.get(), Items.EGG,
                ModItems.TSUYU.get(), ModItems.KATSU_TOJI.get());
        device(helper, ModBlocks.POT.get(), true, DeviceBlockEntity.BUCKET_AMOUNT,
                ModItems.TOFU.get(), ModItems.WAKAME.get(), ModItems.MISO.get(), ModItems.MISO_SOUP.get());
        device(helper, ModBlocks.POT.get(), true, DeviceBlockEntity.BUCKET_AMOUNT,
                Items.PORKCHOP, ModItems.TONJIRU_VEGETABLES.get(), ModItems.MISO.get(), ModItems.TONJIRU.get());
        device(helper, ModBlocks.GRILL.get(), false, 0, ModItems.SALT_ONIGIRI.get(),
                ModItems.SOY_SAUCE.get(), null, ModItems.YAKI_ONIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP4eDishIsServedAndEatenAndTheVesselReturns(GameTestHelper helper) {
        List<Item[]> menus = List.of(
                new Item[] { ModItems.TUNAMAYO_ONIGIRI.get(), ModItems.COOKED_RICE.get(), ModItems.TUNA_MAYO.get() },
                new Item[] { ModItems.MENTAIKO_ONIGIRI.get(), ModItems.COOKED_RICE.get(), ModItems.MENTAIKO.get() },
                new Item[] { ModItems.KOMBU_ONIGIRI.get(), ModItems.COOKED_RICE.get(), ModItems.KOMBU_TSUKUDANI.get() },
                new Item[] { ModItems.OKAKA_ONIGIRI.get(), ModItems.COOKED_RICE.get(), ModItems.KATSUOBUSHI.get() },
                new Item[] { ModItems.SHIGURE_ONIGIRI.get(), ModItems.COOKED_RICE.get(), ModItems.BEEF_SHIGURENI.get() },
                new Item[] { ModItems.YAKI_ONIGIRI.get(), ModItems.SALT_ONIGIRI.get(), ModItems.SOY_SAUCE.get() },
                new Item[] { ModItems.FUTOMAKI.get(), ModItems.FUTOMAKI_BASE_3.get(),
                        ModCrops.produce("scallion").asItem() },
                new Item[] { ModItems.HIAYAYAKKO.get(), ModItems.TOFU.get(),
                        ModCrops.produce("scallion").asItem(), ModCrops.produce("ginger").asItem(),
                        ModItems.KATSUOBUSHI.get(), ModItems.SOY_SAUCE.get() },
                new Item[] { ModItems.GYUDON.get(), ModItems.COOKED_RICE.get(),
                        ModItems.SIMMERED_BEEF.get(), ModItems.RED_GINGER.get() },
                new Item[] { ModItems.OYAKODON.get(), ModItems.COOKED_RICE.get(),
                        ModItems.OYAKO_TOJI.get(), ModCrops.produce("scallion").asItem() },
                new Item[] { ModItems.MISO_SOUP.get(), ModItems.TOFU.get(),
                        ModItems.WAKAME.get(), ModItems.MISO.get() },
                new Item[] { ModItems.TONJIRU.get(), Items.PORKCHOP,
                        ModItems.TONJIRU_VEGETABLES.get(), ModItems.MISO.get() },
                new Item[] { ModItems.SALMON_CHAZUKE.get(), ModItems.COOKED_RICE.get(),
                        ModItems.GRILLED_SALMON.get(), ModItems.GREEN_TEA.get() },
                new Item[] { ModItems.MENTAIKO_CHAZUKE.get(), ModItems.COOKED_RICE.get(),
                        ModItems.MENTAIKO.get(), ModItems.GREEN_TEA.get() },
                new Item[] { ModItems.KATSUDON.get(), ModItems.COOKED_RICE.get(), ModItems.KATSU_TOJI.get() });
        for (int i = 0; i < menus.size(); i++) {
            Item[] menu = menus.get(i);
            FixedDish definition = P4eDishes.ALL.get(i);
            check(helper, !definition.effects().isEmpty(), menu[0] + " has no effect assigned");
            check(helper, definition.ingredients().size() == menu.length - 1,
                    menu[0] + " has the wrong number of parts");
            check(helper, definition.id().equals(BuiltInRegistries.ITEM.getKey(menu[0]).toString()),
                    "the dish definition and menu are out of order");
            BlockState vessel = vessel(definition);
            serve(helper, vessel, menu[0], Quality.SUPERB);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void assembledDishesKeepTheWeakestPartQuality(GameTestHelper helper) {
        List<Item[]> parts = List.of(
                new Item[] { ModItems.TOFU.get(), ModCrops.produce("scallion").asItem(),
                        ModCrops.produce("ginger").asItem(), ModItems.KATSUOBUSHI.get(),
                        ModItems.SOY_SAUCE.get() },
                new Item[] { ModItems.COOKED_RICE.get(), ModItems.SIMMERED_BEEF.get(),
                        ModItems.RED_GINGER.get() },
                new Item[] { ModItems.COOKED_RICE.get(), ModItems.OYAKO_TOJI.get(),
                        ModCrops.produce("scallion").asItem() },
                new Item[] { ModItems.COOKED_RICE.get(), ModItems.GRILLED_SALMON.get(),
                        ModItems.GREEN_TEA.get() },
                new Item[] { ModItems.COOKED_RICE.get(), ModItems.MENTAIKO.get(),
                        ModItems.GREEN_TEA.get() },
                new Item[] { ModItems.COOKED_RICE.get(), ModItems.KATSU_TOJI.get() });
        List<FixedDish> dishes = List.of(P4eDishes.HIAYAYAKKO, P4eDishes.GYUDON, P4eDishes.OYAKODON,
                P4eDishes.SALMON_CHAZUKE, P4eDishes.MENTAIKO_CHAZUKE, P4eDishes.KATSUDON);
        int[] cells = { 0, 2, 6, 8, 1 };
        for (int i = 0; i < dishes.size(); i++) {
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
            helper.setBlock(VESSEL, vessel(dishes.get(i)));
            Item[] set = parts.get(i);
            for (int j = 0; j < set.length; j++) {
                Player cook = player(helper);
                ItemStack part = j == 0 ? quality(set[j], Quality.FINE) : new ItemStack(set[j]);
                cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
                check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                                InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, cells[j]))
                                == ItemInteractionResult.SUCCESS,
                        "the vessel refused the part " + set[j]);
            }
            VesselBlockEntity contents = helper.getBlockEntity(VESSEL);
            ItemStack assembled = contents.contents().placedItems().get(0);
            check(helper, contents.contents().count() == 1
                            && BuiltInRegistries.ITEM.getKey(assembled.getItem()).toString().equals(dishes.get(i).id()),
                    "the parts did not become " + dishes.get(i).id() + ": " + contents.contents().placedItems());
            check(helper, ModDataComponents.getQuality(assembled) == Quality.FINE,
                    dishes.get(i).id() + " did not keep the weakest part quality");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void oyakodonIsNotAKaisendonName(GameTestHelper helper) {
        String kaisendon = KaisendonNaming.nameKey(List.of(
                "rice_to_meet_you:grilled_salmon", "rice_to_meet_you:ikura"));
        check(helper, !kaisendon.equals(P4eDishes.OYAKODON.id()),
                "the kaisendon naming collided with oyakodon: " + kaisendon);
        check(helper, ModItems.OYAKODON.get() != ModItems.KAISENDON.get(),
                "oyakodon and kaisendon share one item");
        helper.succeed();
    }

    private static void prepRecipe(GameTestHelper helper, String path, Item input, Item second, Item result) {
        PrepTableRecipe recipe = (PrepTableRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path))
                .orElseThrow().value();
        boolean matches = recipe.input().test(new ItemStack(input))
                && recipe.second().test(new ItemStack(second));
        if (result == null) {
            check(helper, !matches, path + " accepted the skipped pair " + input + " + " + second);
        } else {
            check(helper, matches, path + " does not take " + input + " + " + second);
            check(helper, recipe.result().getItem() == result, "the wrong result for " + path);
        }
    }

    private static ItemStack grip(GameTestHelper helper, Item input, Item second, Item expected, ItemStack held) {
        var holder = GripRecipes.find(helper.getLevel(), new ItemStack(input), new ItemStack(second),
                held, ItemStack.EMPTY);
        check(helper, holder != null, "no grip recipe for " + input + " + " + second);
        GripRecipe recipe = holder.value();
        check(helper, recipe.result().getItem() == expected, "grip made the wrong dish: " + recipe.result());
        ItemStack made = GripRecipes.create(recipe, Quality.FINE);
        check(helper, made.getItem() == expected, "creative grip did not make " + expected);
        check(helper, ModDataComponents.getQuality(made) == Quality.FINE, "grip lost the part quality");
        return made;
    }

    private static void prep(GameTestHelper helper, Item input, Item second, Item expected) {
        helper.getLevel().destroyBlock(helper.absolutePos(PREP), false);
        clearDrops(helper);
        helper.setBlock(PREP, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        PrepTableBlockEntity table = helper.getBlockEntity(PREP);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        Player first = player(helper);
        BlockState state = helper.getBlockState(PREP);
        BlockPos abs = helper.absolutePos(PREP);
        placeOnTable(helper, state, abs, 0.625D, new ItemStack(input));
        placeOnTable(helper, state, abs, 0.875D, new ItemStack(second));
        check(helper, state.useWithoutItem(helper.getLevel(), first, prepHit(abs))
                        == InteractionResult.SUCCESS,
                "bare hand did not work the prep table for " + input);
        ItemStack made = takeDrop(helper, expected);
        if (expected == null) {
            check(helper, made.isEmpty(), "the prep table made " + input + " out of order");
        } else {
            check(helper, made.getItem() == expected, "the prep table did not make " + expected);
        }
        helper.getLevel().destroyBlock(abs, false);
    }

    private static void device(GameTestHelper helper, Block block, boolean heat, int water,
                               Item a, Item b, Item c, Item expected) {
        helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        helper.setBlock(POS, block.defaultBlockState());
        if (heat) {
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        }
        WaitTime.setSpeedMultiplierOverride(20.0D);
        DeviceBlockEntity device = helper.getBlockEntity(POS);
        if (water > 0) {
            device.fillWater(water, false);
        }
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, port != null, "no item port on the device");
        port.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(a), false);
        port.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(b), false);
        if (c != null) {
            port.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(c), false);
        }
        UUID worker = UUID.randomUUID();
        try {
            check(helper, device.startHandWork(worker), "the device did not start the work");
            WorkRecordManager.complete(worker, Vec3.atCenterOf(helper.absolutePos(POS)),
                    helper.absolutePos(POS), List.of(CheckOutcome.GREAT), device);
            tick(device, 60);
            ItemStack made = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, made.getItem() == expected, "the device made " + made + " instead of " + expected);
            check(helper, ModDataComponents.getQuality(made) == Quality.SUPERB,
                    expected + " did not carry the work quality");
        } finally {
            WorkRecordManager.discard(worker, helper.absolutePos(POS));
            WaitTime.setSpeedMultiplierOverride(null);
            helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        }
    }

    private static void serve(GameTestHelper helper, BlockState vessel, Item dish, Quality quality) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, vessel);
        ServerPlayer server = helper.makeMockServerPlayerInLevel();
        ItemStack stack = quality(dish, quality);
        server.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5D, 0), Direction.UP, abs, false);
        check(helper, helper.getBlockState(VESSEL).useItemOn(stack, helper.getLevel(), server,
                        InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the vessel refused " + dish);
        VesselBlockEntity contents = helper.getBlockEntity(VESSEL);
        check(helper, contents.contents().count() == 1
                        && contents.contents().placedItems().get(0).getItem() == dish,
                "the vessel did not hold " + dish);
        check(helper, contents.contents().placedItems().get(0).has(DataComponents.FOOD),
                dish + " is not edible");
        check(helper, ModDataComponents.getQuality(contents.contents().placedItems().get(0)) == quality,
                dish + " lost its quality");
        ServerPlayer eater = helper.makeMockServerPlayerInLevel();
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater, hit)
                        == InteractionResult.SUCCESS,
                "the vessel refused to serve " + dish);
        check(helper, helper.getBlockState(VESSEL).is(vessel.getBlock()), "the vessel was removed after " + dish);
    }

    private static BlockState vessel(FixedDish dish) {
        String id = dish.vessel();
        Block block = id.equals("plate") ? ModBlocks.PLATE.get()
                : id.equals("donburi") ? ModBlocks.DONBURI.get()
                : id.equals("chawan") ? ModBlocks.CHAWAN.get()
                : ModBlocks.SUSHI_GETA.get();
        return block.defaultBlockState();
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

    private static void placeOnTable(GameTestHelper helper, BlockState state, BlockPos abs,
                                     double z, ItemStack stack) {
        check(helper, state.useItemOn(stack.copy(), helper.getLevel(), player(helper),
                        InteractionHand.MAIN_HAND, new BlockHitResult(
                                new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + z),
                                Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS,
                "the material was not placed on the table at " + z);
    }

    private static BlockHitResult prepHit(BlockPos pos) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.625D),
                Direction.UP, pos, false);
    }

    private static ItemStack takeDrop(GameTestHelper helper, Item expected) {
        ItemStack taken = ItemStack.EMPTY;
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            if (expected == null || entity.getItem().getItem() == expected) {
                taken = entity.getItem().copy();
            }
            entity.discard();
        }
        return taken;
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

    private static BlockHitResult hitFor(GameTestHelper helper, BlockPos local, int cell) {
        BlockPos abs = helper.absolutePos(local);
        int column = cell % 3;
        int row = cell / 3;
        return new BlockHitResult(new Vec3(abs.getX() + (column + 0.5D) / 3.0D,
                abs.getY() + 1.0D, abs.getZ() + (row + 0.5D) / 3.0D), Direction.UP, abs, false);
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
