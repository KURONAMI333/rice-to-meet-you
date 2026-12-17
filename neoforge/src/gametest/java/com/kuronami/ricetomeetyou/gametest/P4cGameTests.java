package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P4cDishes;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P4-C: 0.4 の「返す」の族。生串・中間品のレシピ、焼き台・フライパンの手作業、皿に盛って食べるまで。 */
@GameTestHolder("rice_to_meet_you")
public class P4cGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final BlockPos PREP = new BlockPos(1, 1, 1);

    private static final List<String> YAKITORI = List.of(
            "yakitori_negima", "yakitori_negima_tare",
            "yakitori_tsukune", "yakitori_tsukune_tare",
            "yakitori_kawa", "yakitori_kawa_tare",
            "yakitori_reba", "yakitori_reba_tare",
            "yakitori_bonjiri", "yakitori_bonjiri_tare",
            "yakitori_sunagimo", "yakitori_sunagimo_tare",
            "yakitori_hatsu", "yakitori_hatsu_tare");

    private static final List<String> DEVICE_RECIPES = List.of(
            "grill/yakitori_negima", "grill/yakitori_negima_tare",
            "grill/yakitori_tsukune", "grill/yakitori_tsukune_tare",
            "grill/yakitori_kawa", "grill/yakitori_kawa_tare",
            "grill/yakitori_reba", "grill/yakitori_reba_tare",
            "grill/yakitori_bonjiri", "grill/yakitori_bonjiri_tare",
            "grill/yakitori_sunagimo", "grill/yakitori_sunagimo_tare",
            "grill/yakitori_hatsu", "grill/yakitori_hatsu_tare",
            "grill/salt_grilled_mackerel", "grill/saikyo_grilled_salmon",
            "grill/grilled_beef_tongue", "pan/dashimaki_tamago", "pan/grilled_okonomiyaki");

    private static final List<String> PREP_RECIPES = List.of(
            "negima_skewer_raw", "tsukune_mix", "tsukune_skewer_raw", "kawa_skewer_raw",
            "reba_skewer_raw", "bonjiri_skewer_raw", "sunagimo_skewer_raw", "hatsu_skewer_raw");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP4cRecipesLoad(GameTestHelper helper) {
        for (String path : DEVICE_RECIPES) {
            DeviceRecipe recipe = recipe(helper, path);
            check(helper, recipe.requiresHandWork(), path + " has no hand work");
            check(helper, recipe.resultCarriesQuality(), path + " does not carry quality");
            check(helper, recipe.result().getItem() != Items.AIR, path + " has no result");
        }
        for (String path : List.of("fermentation/saikyo_salmon", "fermentation/okonomiyaki_batter")) {
            DeviceRecipe recipe = recipe(helper, path);
            check(helper, !recipe.requiresHandWork(), path + " should not need hand work");
            check(helper, recipe.result().getItem() != Items.AIR, path + " has no result");
        }
        for (String path : PREP_RECIPES) {
            var found = helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path));
            check(helper, found.isPresent(), "prep table recipe is missing: " + path);
        }
        check(helper, P4cDishes.ALL.size() == 20, "P4-C must register exactly 20 dishes");
        for (FixedDish dish : P4cDishes.ALL) {
            check(helper, DishCatalog.FIXED.contains(dish), dish.id() + " was not registered");
        }
        for (FixedDish dish : List.of(P4cDishes.SALT_GRILLED_MACKEREL, P4cDishes.SAIKYO_GRILLED_SALMON)) {
            check(helper, BowlAssembly.BOWL_DISH_IDS.contains(dish.id()),
                    dish.id() + " is not assembled from the grilled intermediate on the plate");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableMakesEveryRawSkewer(GameTestHelper helper) {
        raw(helper, ModItems.YAKITORI_SKEWER_RAW.get(), ModCrops.produce("scallion").asItem(),
                ModItems.NEGIMA_SKEWER_RAW.get());
        raw(helper, Items.CHICKEN, ModCrops.produce("scallion").asItem(), ModItems.TSUKUNE_MIX.get());
        raw(helper, ModItems.TSUKUNE_MIX.get(), Items.STICK, ModItems.TSUKUNE_SKEWER_RAW.get());
        raw(helper, ModItems.CHICKEN_SKIN.get(), Items.STICK, ModItems.KAWA_SKEWER_RAW.get());
        raw(helper, ModItems.CHICKEN_LIVER.get(), Items.STICK, ModItems.REBA_SKEWER_RAW.get());
        raw(helper, ModItems.CHICKEN_BONJIRI.get(), Items.STICK, ModItems.BONJIRI_SKEWER_RAW.get());
        raw(helper, ModItems.CHICKEN_GIZZARD.get(), Items.STICK, ModItems.SUNAGIMO_SKEWER_RAW.get());
        raw(helper, ModItems.CHICKEN_HEART.get(), Items.STICK, ModItems.HATSU_SKEWER_RAW.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void barrelPicklesSalmonAndMixesOkonomiyakiBatter(GameTestHelper helper) {
        DeviceBlockEntity barrel = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.SALMON_FILLET.get(), ModItems.MISO.get());
        tick(barrel, 70);
        check(helper, output(barrel).is(ModItems.SAIKYO_SALMON.get()),
                "barrel did not pickle salmon in miso");
        reset();

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        barrel = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.WHEAT_FLOUR.get(), Items.EGG, ModCrops.produce("cabbage").asItem());
        tick(barrel, 70);
        check(helper, output(barrel).is(ModItems.OKONOMIYAKI_BATTER.get()),
                "barrel did not mix flour, egg and cabbage into batter");
        reset();
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillMakesEveryYakitoriWithTurningQuality(GameTestHelper helper) {
        Item[][] parts = {
                { ModItems.NEGIMA_SKEWER_RAW.get(), ModItems.YAKITORI_NEGIMA.get() },
                { ModItems.NEGIMA_SKEWER_RAW.get(), ModItems.YAKITORI_NEGIMA_TARE.get() },
                { ModItems.TSUKUNE_SKEWER_RAW.get(), ModItems.YAKITORI_TSUKUNE.get() },
                { ModItems.TSUKUNE_SKEWER_RAW.get(), ModItems.YAKITORI_TSUKUNE_TARE.get() },
                { ModItems.KAWA_SKEWER_RAW.get(), ModItems.YAKITORI_KAWA.get() },
                { ModItems.KAWA_SKEWER_RAW.get(), ModItems.YAKITORI_KAWA_TARE.get() },
                { ModItems.REBA_SKEWER_RAW.get(), ModItems.YAKITORI_REBA.get() },
                { ModItems.REBA_SKEWER_RAW.get(), ModItems.YAKITORI_REBA_TARE.get() },
                { ModItems.BONJIRI_SKEWER_RAW.get(), ModItems.YAKITORI_BONJIRI.get() },
                { ModItems.BONJIRI_SKEWER_RAW.get(), ModItems.YAKITORI_BONJIRI_TARE.get() },
                { ModItems.SUNAGIMO_SKEWER_RAW.get(), ModItems.YAKITORI_SUNAGIMO.get() },
                { ModItems.SUNAGIMO_SKEWER_RAW.get(), ModItems.YAKITORI_SUNAGIMO_TARE.get() },
                { ModItems.HATSU_SKEWER_RAW.get(), ModItems.YAKITORI_HATSU.get() },
                { ModItems.HATSU_SKEWER_RAW.get(), ModItems.YAKITORI_HATSU_TARE.get() }
        };
        for (int i = 0; i < parts.length; i++) {
            boolean tare = i % 2 == 1;
            turn(helper, new ItemStack(parts[i][0]), tare ? ModItems.SAUCE.get() : ModItems.SALT.get(),
                    parts[i][1], YAKITORI.get(i));
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillMakesMackerelSaikyoSalmonAndBeefTongue(GameTestHelper helper) {
        turn(helper, new ItemStack(ModItems.MACKEREL_FILLET.get()), ModItems.SALT.get(),
                ModItems.GRILLED_MACKEREL.get(), "grilled mackerel");
        turn(helper, new ItemStack(ModItems.SAIKYO_SALMON.get()), null,
                ModItems.GRILLED_SAIKYO_SALMON.get(), "grilled saikyo salmon");
        turn(helper, new ItemStack(ModItems.BEEF_TONGUE.get()), ModItems.SALT.get(),
                ModItems.GRILLED_BEEF_TONGUE.get(), "grilled beef tongue");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void panMakesDashimakiAndOkonomiyakiWithTurningQuality(GameTestHelper helper) {
        Item[][] cases = {
                { Items.EGG, ModItems.DASHI.get(), ModItems.SOY_SAUCE.get() },
                { ModItems.OKONOMIYAKI_BATTER.get(), Items.PORKCHOP, ModItems.TEMPURA_CRUMBS.get() }
        };
        Item[] results = { ModItems.DASHIMAKI_TAMAGO.get(), ModItems.GRILLED_OKONOMIYAKI.get() };
        String[] names = { "dashimaki tamago", "grilled okonomiyaki" };
        for (int i = 0; i < cases.length; i++) {
            DeviceBlockEntity pan = place(helper, ModBlocks.PAN.get(), true);
            insert(helper, cases[i]);
            UUID worker = UUID.randomUUID();
            check(helper, pan.startHandWork(worker), names[i] + ": the pan did not start turning");
            WorkRecordManager.complete(worker, Vec3.atCenterOf(helper.absolutePos(POS)),
                    helper.absolutePos(POS), List.of(CheckOutcome.GREAT), pan);
            tick(pan, 60);
            check(helper, output(pan).getItem() == results[i], names[i] + ": the pan made " + output(pan));
            check(helper, ModDataComponents.getQuality(output(pan)) == Quality.SUPERB,
                    names[i] + " did not carry the turning quality");
            reset();
            WorkRecordManager.discard(worker, POS);
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP4cDishIsServedFromAPlateAndThePlateReturns(GameTestHelper helper) {
        for (FixedDish dish : P4cDishes.ALL) {
            helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
            ServerPlayer eater = helper.makeMockServerPlayerInLevel();
            ItemStack served = quality(item(dish.id()), Quality.FINE);
            placeDish(helper, served, eater);
            check(helper, vessel(helper).contents().count() == 1, dish.id() + " was not placed on the plate");
            eat(helper, eater);
            check(helper, !dish.effects().isEmpty(), dish.id() + " has no effect");
            for (String effectId : dish.effects()) {
                var holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(effectId));
                check(helper, holder.isPresent() && eater.hasEffect(holder.get()),
                        dish.id() + " did not give " + effectId);
            }
            check(helper, helper.getBlockState(VESSEL).is(ModBlocks.PLATE.get()), dish.id() + " removed the plate");
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void okonomiyakiTakesTheLowestPartQuality(GameTestHelper helper) {
        List<ItemStack> parts = new ArrayList<>();
        parts.add(quality(ModItems.GRILLED_OKONOMIYAKI.get(), Quality.SUPERB));
        parts.add(quality(ModItems.OKONOMI_SAUCE.get(), Quality.SUPERB));
        parts.add(quality(ModItems.MAYONNAISE.get(), Quality.POOR));
        parts.add(quality(ModItems.KATSUOBUSHI.get(), Quality.SUPERB));
        ItemStack assembled = BowlAssembly.assemble(P4cDishes.OKONOMIYAKI, parts);
        check(helper, assembled.getItem() == ModItems.OKONOMIYAKI.get(), "okonomiyaki was not assembled");
        check(helper, ModDataComponents.getQuality(assembled) == Quality.POOR,
                "a poor part did not make a poor okonomiyaki");
        check(helper, DishEffects.isCatalogDish(assembled), "okonomiyaki is not a catalog dish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void okonomiyakiIsAssembledFromPartsOnThePlate(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        Item[] parts = { ModItems.GRILLED_OKONOMIYAKI.get(), ModItems.OKONOMI_SAUCE.get(),
                ModItems.MAYONNAISE.get(), ModItems.KATSUOBUSHI.get() };
        int[] cells = { 0, 2, 6, 8 };
        for (int i = 0; i < parts.length; i++) {
            Player cook = mockPlayer(helper, ItemStack.EMPTY, false);
            ItemStack part = i == 0 ? quality(parts[i], Quality.FINE) : new ItemStack(parts[i]);
            cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
            check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                            InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, cells[i]))
                            == ItemInteractionResult.SUCCESS,
                    "the plate refused the part " + parts[i]);
        }
        VesselBlockEntity vessel = vessel(helper);
        check(helper, vessel.contents().count() == 1
                        && vessel.contents().placedItems().get(0).getItem() == ModItems.OKONOMIYAKI.get(),
                "the parts on the plate did not become okonomiyaki: " + vessel.contents().placedItems());
        check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                "okonomiyaki did not keep the grilled part quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grilledFishAreAssembledFromPartsOnThePlate(GameTestHelper helper) {
        Item[][] allParts = {
                { ModItems.GRILLED_MACKEREL.get(), ModItems.GRATED_DAIKON.get() },
                { ModItems.GRILLED_SAIKYO_SALMON.get(), ModItems.GRATED_DAIKON.get() }
        };
        FixedDish[] dishes = { P4cDishes.SALT_GRILLED_MACKEREL, P4cDishes.SAIKYO_GRILLED_SALMON };
        int[][] cells = { { 0, 2 }, { 0, 2 } };
        for (int d = 0; d < dishes.length; d++) {
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
            helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
            for (int i = 0; i < allParts[d].length; i++) {
                Player cook = mockPlayer(helper, ItemStack.EMPTY, false);
                ItemStack part = i == 0 ? quality(allParts[d][i], Quality.FINE) : new ItemStack(allParts[d][i]);
                cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
                check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                                InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, cells[d][i]))
                                == ItemInteractionResult.SUCCESS,
                        dishes[d].id() + ": the plate refused " + allParts[d][i]);
            }
            VesselBlockEntity vessel = vessel(helper);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == item(dishes[d].id()),
                    dishes[d].id() + " did not assemble from parts: " + vessel.contents().placedItems());
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                    dishes[d].id() + " did not keep the grilled part quality");
        }
        helper.succeed();
    }

    private static BlockHitResult hitFor(GameTestHelper helper, BlockPos local, int cell) {
        BlockPos abs = helper.absolutePos(local);
        int column = cell % 3;
        int row = cell / 3;
        return new BlockHitResult(new Vec3(abs.getX() + (column + 0.5D) / 3.0D,
                abs.getY() + 1.0D, abs.getZ() + (row + 0.5D) / 3.0D), Direction.UP, abs, false);
    }

    private static void raw(GameTestHelper helper, Item input, Item second, Item expected) {
        helper.setBlock(PREP, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        Player player = mockPlayer(helper, new ItemStack(input), false);
        BlockState state = helper.getBlockState(PREP);
        BlockPos abs = helper.absolutePos(PREP);
        check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                player, InteractionHand.MAIN_HAND, prepHit(abs, false)) == ItemInteractionResult.SUCCESS,
                "material was not placed on the prep table");
        Player withSecond = mockPlayer(helper, new ItemStack(second), false);
        check(helper, state.useItemOn(withSecond.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                withSecond, InteractionHand.MAIN_HAND, prepHit(abs, true)) == ItemInteractionResult.SUCCESS,
                "second material was not placed on the prep table");
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, prepHit(abs, false)) == InteractionResult.SUCCESS,
                "bare hand could not finish the prep work");
        boolean made = false;
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                made = true;
            }
        }
        check(helper, made, "prep table did not make " + expected);
        helper.getLevel().destroyBlock(abs, true);
    }

    private static void turn(GameTestHelper helper, ItemStack input, Item seasoning, Item expected, String name) {
        DeviceBlockEntity grill = place(helper, ModBlocks.GRILL.get(), true);
        IItemHandler port = port(helper);
        port.insertItem(DeviceBlockEntity.INPUT_A, input, false);
        if (seasoning != null) {
            port.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(seasoning), false);
        }
        UUID worker = UUID.randomUUID();
        check(helper, grill.startHandWork(worker), name + ": the grill did not start turning");
        WorkRecordManager.complete(worker, Vec3.atCenterOf(helper.absolutePos(POS)),
                helper.absolutePos(POS), List.of(CheckOutcome.GREAT), grill);
        tick(grill, 60);
        check(helper, output(grill).getItem() == expected, name + ": the grill made " + output(grill));
        check(helper, ModDataComponents.getQuality(output(grill)) == Quality.SUPERB,
                name + " did not carry the turning quality");
        reset();
        WorkRecordManager.discard(worker, POS);
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
    }

    private static DeviceBlockEntity place(GameTestHelper helper, net.minecraft.world.level.block.Block block,
                                           boolean heat) {
        helper.setBlock(POS, block.defaultBlockState());
        if (heat) {
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        }
        WaitTime.setSpeedMultiplierOverride(20.0D);
        return helper.getBlockEntity(POS);
    }

    private static void insert(GameTestHelper helper, Item... items) {
        IItemHandler port = port(helper);
        for (int i = 0; i < items.length; i++) {
            port.insertItem(DeviceBlockEntity.INPUT_A + i, new ItemStack(items[i]), false);
        }
    }

    private static IItemHandler port(GameTestHelper helper) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, items != null, "no item port on the device");
        return items;
    }

    private static ItemStack output(DeviceBlockEntity device) {
        return device.stackInSlot(DeviceBlockEntity.OUTPUT);
    }

    private static DeviceRecipe recipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void reset() {
        WaitTime.setSpeedMultiplierOverride(null);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static VesselBlockEntity vessel(GameTestHelper helper) {
        return helper.getBlockEntity(VESSEL);
    }

    private static void placeDish(GameTestHelper helper, ItemStack stack, ServerPlayer player) {
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(helper, helper.getBlockState(VESSEL).useItemOn(stack, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the plate refused " + BowlAssembly.idOf(stack));
    }

    private static void eat(GameTestHelper helper, ServerPlayer player) {
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), player, hit)
                == InteractionResult.SUCCESS, "the plate refused to serve the dish");
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult prepHit(BlockPos pos, boolean secondRow) {
        double z = secondRow ? 0.875D : 0.625D;
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
