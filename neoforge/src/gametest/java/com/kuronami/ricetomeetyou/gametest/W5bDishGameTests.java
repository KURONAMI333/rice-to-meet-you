package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishTooltip;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** W5b: 鍋・揚げ鍋・焼き台の料理と、丼の固定メニュー・替え玉。右クリック入口から通す。 */
@GameTestHolder("rice_to_meet_you")
public class W5bDishGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final ResourceLocation OIL = ResourceLocation.fromNamespaceAndPath(MOD, "soybean_oil");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyW5bRecipeLoadsWithQualityAndHandWork(GameTestHelper helper) {
        for (String path : List.of("pot/boiled_noodles_thin", "pot/boiled_noodles_thick",
                "fryer/shrimp_tempura", "fryer/squid_tempura", "fryer/pumpkin_tempura",
                "grill/yakitori_momo", "grill/yakitori_momo_tare", "grill/salt_grilled_salmon")) {
            DeviceRecipe recipe = deviceRecipe(helper, path);
            check(helper, recipe.requiresHandWork(), path + " has no hand work");
            check(helper, recipe.resultCarriesQuality(), path + " does not carry quality");
            check(helper, !recipe.hasPoorResult(), path + " still names a separate poor result");
            check(helper, recipe.result().getItem() != Items.AIR, path + " has no result");
        }
        DeviceRecipe shrimp = deviceRecipe(helper, "fryer/shrimp_tempura");
        check(helper, shrimp.byproduct().getItem() == ModItems.TEMPURA_CRUMBS.get(),
                "frying shrimp does not make tempura crumbs");
        check(helper, shrimp.fluid().equals(OIL), "fryer does not use soybean oil");
        for (String path : List.of("battered_shrimp", "battered_squid", "battered_pumpkin",
                "yakitori_skewer_raw", "grated_daikon")) {
            check(helper, helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path)).isPresent(),
                    "prep table recipe is missing: " + path);
        }
        check(helper, com.kuronami.ricetomeetyou.dish.DishCatalog.SALT_GRILLED_SALMON.ingredients()
                .contains("rice_to_meet_you:grated_daikon"), "grilled salmon has no daikon garnish");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potLiftsNoodlesWithQualityAndPoorForm(GameTestHelper helper) {
        DeviceBlockEntity device = heatDevice(helper, ModBlocks.POT.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.CHUKA_MEN_THIN.get()), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        ItemStack strainer = new ItemStack(ModItems.NOODLE_STRAINER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, strainer);
        check(helper, helper.getBlockState(POS).useItemOn(strainer, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit(helper)) == ItemInteractionResult.SUCCESS,
                "the noodle strainer did not start the lift work");
        finish(device, player, CheckOutcome.GREAT);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.BOILED_NOODLES_THIN.get(), "the pot did not boil thin noodles");
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.SUPERB, "the boiled noodles did not get the work quality");

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        DeviceBlockEntity second = heatDevice(helper, ModBlocks.POT.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.CHUKA_MEN_THIN.get()), false);
        second.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player again = player(helper);
        again.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NOODLE_STRAINER.get()));
        helper.getBlockState(POS).useItemOn(again.getItemInHand(InteractionHand.MAIN_HAND),
                helper.getLevel(), again, InteractionHand.MAIN_HAND, hit(helper));
        finish(second, again, CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS);
        check(helper, second.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.BOILED_NOODLES_THIN.get(), "poor noodles are a separate item");
        check(helper, ModDataComponents.getQuality(second.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.POOR, "poor noodles do not carry the POOR quality");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void heatIsRequiredToStartHandWork(GameTestHelper helper) {
        Block[] blocks = { ModBlocks.POT.get(), ModBlocks.FRYER.get(), ModBlocks.GRILL.get() };
        Item[] inputs = { ModItems.CHUKA_MEN_THIN.get(), ModItems.BATTERED_SHRIMP.get(),
                ModItems.YAKITORI_SKEWER_RAW.get() };
        for (int i = 0; i < blocks.length; i++) {
            helper.setBlock(POS, blocks[i].defaultBlockState());
            DeviceBlockEntity device = helper.getBlockEntity(POS);
            port(helper).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(inputs[i]), false);
            if (device.deviceKind() == com.kuronami.ricetomeetyou.device.DeviceKind.GRILL) {
                port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SALT.get()), false);
            }
            if (device.deviceKind() == com.kuronami.ricetomeetyou.device.DeviceKind.FRYER) {
                device.fillFluid(OIL, 1000, false);
            } else if (device.acceptedFluid() != null) {
                device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
            }
            Player player = player(helper);
            int before = WorkRecordManager.recordCount();
            if (device.deviceKind() == com.kuronami.ricetomeetyou.device.DeviceKind.POT) {
                ItemStack strainer = new ItemStack(ModItems.NOODLE_STRAINER.get());
                player.setItemInHand(InteractionHand.MAIN_HAND, strainer);
                helper.getBlockState(POS).useItemOn(strainer, helper.getLevel(), player,
                        InteractionHand.MAIN_HAND, hit(helper));
            } else {
                helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper));
            }
            check(helper, WorkRecordManager.recordCount() == before,
                    blocks[i] + " started hand work without a heat source");
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerMakesTempuraCrumbsAndBurntShrimp(GameTestHelper helper) {
        DeviceBlockEntity device = heatDevice(helper, ModBlocks.FRYER.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.BATTERED_SHRIMP.get()), false);
        device.fillFluid(OIL, 1000, false);
        Player player = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper));
        finish(device, player, CheckOutcome.GREAT, CheckOutcome.GOOD);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.SHRIMP_TEMPURA.get(), "the fryer did not make shrimp tempura");
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.FINE, "tempura quality is wrong");
        boolean crumbs = false;
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == ModItems.TEMPURA_CRUMBS.get()) {
                crumbs = true;
            }
        }
        check(helper, crumbs, "tempura crumbs were not dropped");

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        DeviceBlockEntity second = heatDevice(helper, ModBlocks.FRYER.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.BATTERED_SHRIMP.get()), false);
        second.fillFluid(OIL, 1000, false);
        Player again = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), again, hit(helper));
        finish(second, again, CheckOutcome.MISS, CheckOutcome.MISS);
        check(helper, second.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.SHRIMP_TEMPURA.get(), "burnt tempura is not the poor form");
        check(helper, ModDataComponents.getQuality(second.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.POOR, "burnt tempura does not have poor quality");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillMakesYakitoriAndSaltGrilledSalmon(GameTestHelper helper) {
        DeviceBlockEntity device = heatDevice(helper, ModBlocks.GRILL.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.YAKITORI_SKEWER_RAW.get()), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SALT.get()), false);
        Player player = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper));
        finish(device, player, CheckOutcome.GREAT);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.YAKITORI_MOMO.get(), "the grill did not make yakitori");
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.SUPERB, "yakitori quality is wrong");

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        DeviceBlockEntity tare = heatDevice(helper, ModBlocks.GRILL.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.YAKITORI_SKEWER_RAW.get()), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SAUCE.get()), false);
        Player tarePlayer = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), tarePlayer, hit(helper));
        finish(tare, tarePlayer, CheckOutcome.GREAT, CheckOutcome.MISS);
        check(helper, tare.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.YAKITORI_MOMO_TARE.get(), "tare sauce did not make tare yakitori");

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        DeviceBlockEntity second = heatDevice(helper, ModBlocks.GRILL.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.SALMON), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SALT.get()), false);
        Player again = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), again, hit(helper));
        finish(second, again, CheckOutcome.MISS, CheckOutcome.MISS);
        check(helper, second.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.SALT_GRILLED_SALMON.get(), "burnt salmon is not the poor form");
        check(helper, ModDataComponents.getQuality(second.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.POOR, "burnt salmon does not have poor quality");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void autoPathProducesRegularQuality(GameTestHelper helper) {
        DeviceBlockEntity device = heatDevice(helper, ModBlocks.GRILL.get());
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.YAKITORI_SKEWER_RAW.get()), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SALT.get()), false);
        check(helper, device.autoWork(), "automatic work did not complete");
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                == ModItems.YAKITORI_MOMO.get(), "automatic work made nothing");
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.REGULAR, "automatic work did not make regular quality");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorDishNameIsGreyAndUpperQualitiesUseTheirRarity(GameTestHelper helper) {
        ItemStack poor = new ItemStack(ModItems.SALT_GRILLED_SALMON.get());
        ModDataComponents.setQuality(poor, Quality.POOR);
        Component name = poor.get(DataComponents.ITEM_NAME);
        check(helper, name != null, "a poor dish has no item name");
        check(helper, TextColor.fromLegacyFormat(ChatFormatting.GRAY).equals(name.getStyle().getColor()),
                "a poor dish name is not grey: " + name.getStyle().getColor());
        ItemStack fine = new ItemStack(ModItems.SALT_GRILLED_SALMON.get());
        ModDataComponents.setQuality(fine, Quality.FINE);
        check(helper, fine.getRarity() == Rarity.UNCOMMON, "a fine dish is not uncommon rarity");
        ItemStack superb = new ItemStack(ModItems.SALT_GRILLED_SALMON.get());
        ModDataComponents.setQuality(superb, Quality.SUPERB);
        check(helper, superb.getRarity() == Rarity.EPIC, "a superb dish is not epic rarity");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorDishGetsThePoorLabelAndRegularDoesNot(GameTestHelper helper) {
        ItemStack poor = new ItemStack(ModItems.SALT_GRILLED_SALMON.get());
        ModDataComponents.setQuality(poor, Quality.POOR);
        List<Component> lines = DishTooltip.qualityLines(poor);
        check(helper, lines.size() == 1, "a poor dish has no quality label");
        Component label = lines.get(0);
        check(helper, label.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("quality.rice_to_meet_you.poor"),
                "the quality label uses the wrong translation key");
        check(helper, TextColor.fromLegacyFormat(ChatFormatting.GRAY).equals(label.getStyle().getColor()),
                "the quality label is not grey: " + label.getStyle().getColor());

        ItemStack regular = new ItemStack(ModItems.SALT_GRILLED_SALMON.get());
        check(helper, DishTooltip.qualityLines(regular).isEmpty(), "a regular dish got the poor label");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shikomiDaruGivesIKAShiozukeQualityFromHandWork(GameTestHelper helper) {
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            DeviceBlockEntity great = ikaShiozukeBarrel(helper);
            UUID greatWorker = UUID.randomUUID();
            check(helper, great.startHandWork(greatWorker), "the barrel refused ika shiozuke hand work");
            var greatOutcome = WorkRecordManager.complete(greatWorker, Vec3.atCenterOf(helper.absolutePos(POS)),
                    helper.absolutePos(POS), List.of(CheckOutcome.GREAT), great);
            check(helper, greatOutcome.result() == WorkResult.COMPLETED, "great hand work was discarded");
            for (int i = 0; i < 120; i++) {
                great.serverTick();
            }
            ItemStack good = great.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, good.getItem() == ModItems.IKA_SHIOZUKE.get(), "the barrel did not make ika shiozuke");
            check(helper, ModDataComponents.getQuality(good) == Quality.SUPERB,
                    "ika shiozuke did not take the great work quality");

            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
            DeviceBlockEntity poor = ikaShiozukeBarrel(helper);
            UUID poorWorker = UUID.randomUUID();
            check(helper, poor.startHandWork(poorWorker), "the barrel refused the second hand work");
            var poorOutcome = WorkRecordManager.complete(poorWorker, Vec3.atCenterOf(helper.absolutePos(POS)),
                    helper.absolutePos(POS), List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS), poor);
            check(helper, poorOutcome.result() == WorkResult.COMPLETED, "missed hand work was discarded");
            for (int i = 0; i < 120; i++) {
                poor.serverTick();
            }
            ItemStack ruined = poor.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, ruined.getItem() == ModItems.IKA_SHIOZUKE.get(), "missed work made no ika shiozuke");
            check(helper, ModDataComponents.getQuality(ruined) == Quality.POOR,
                    "ika shiozuke from missed work is not poor");
            helper.succeed();
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void brothComponentMarksTheOriginalRamenAndKaedamaKeepsOrderValues(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        vessel(helper).selectOrder(new RamenOrderData("", RamenStyles.JIRO, new int[]{99, -1, 2, 1}));
        check(helper, java.util.Arrays.equals(vessel(helper).ramenOrder().values(), new int[]{2, 0, 2, 1}),
                "out of range order values were not clamped");

        placeAll(helper, List.of(
                new ItemStack(ModItems.TONKOTSU_BROTH.get()),
                new ItemStack(ModItems.SOY_SAUCE.get()),
                quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.SUPERB),
                new ItemStack(ModItems.BEAN_SPROUTS.get()),
                new ItemStack(ModItems.CHASHU.get()),
                new ItemStack(ModCrops.produce("garlic").asItem())));
        ItemStack ramen = vessel(helper).contents().placedItems().get(0);
        RamenOrderData onDish = ModDataComponents.getRamenOrder(ramen);
        check(helper, onDish != null && RamenStyles.JIRO.equals(onDish.dishId())
                && RamenStyles.JIRO.equals(onDish.form())
                && java.util.Arrays.equals(onDish.values(), new int[]{2, 0, 2, 1}),
                "the assembled ramen did not carry the order sheet values");
        check(helper, vessel(helper).ramenOrder().form().isEmpty(), "the used order stayed on the bowl");

        eat(helper);
        ItemStack broth = vessel(helper).contents().placedItems().get(0);
        RamenOrderData onBroth = ModDataComponents.getRamenOrder(broth);
        check(helper, onBroth != null && RamenStyles.JIRO.equals(onBroth.dishId())
                && RamenStyles.JIRO.equals(onBroth.form())
                && java.util.Arrays.equals(onBroth.values(), new int[]{2, 0, 2, 1}),
                "the broth did not carry the original ramen id and order values");

        place(helper, quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.FINE), 0);
        ItemStack refilled = vessel(helper).contents().placedItems().get(0);
        RamenOrderData restored = ModDataComponents.getRamenOrder(refilled);
        check(helper, BowlAssembly.idOf(refilled).equals(RamenStyles.JIRO)
                && ModDataComponents.getQuality(refilled) == Quality.FINE
                && restored != null && RamenStyles.JIRO.equals(restored.form())
                && java.util.Arrays.equals(restored.values(), new int[]{2, 0, 2, 1}),
                "kaedama did not restore the ramen with its order values");
        done(helper);
    }

    private static ItemStack mod(String path) {
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", path)));
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aChosenDishIsNotCutShortByASmallerDish(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        vessel(helper).select("rice_to_meet_you:kake_udon");
        placeAll(helper, List.of(mod("boiled_udon"), mod("tsuyu"), mod("scallion")));
        check(helper, "rice_to_meet_you:kake_udon".equals(
                BowlAssembly.idOf(vessel(helper).contents().placedItems().get(0))),
                "udon placed first became kamaage before the chosen kake udon");

        helper.setBlock(VESSEL, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        vessel(helper).select("rice_to_meet_you:ten_zaru");
        placeAll(helper, List.of(mod("boiled_soba"), mod("nori"), mod("shrimp_tempura")));
        check(helper, "rice_to_meet_you:ten_zaru".equals(
                BowlAssembly.idOf(vessel(helper).contents().placedItems().get(0))),
                "zaru soba cut the chosen ten zaru short");

        helper.setBlock(VESSEL, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        placeAll(helper, List.of(mod("boiled_udon")));
        check(helper, "rice_to_meet_you:kamaage_udon".equals(
                BowlAssembly.idOf(vessel(helper).contents().placedItems().get(0))),
                "udon alone without a choice did not become kamaage");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void anOrderSheetForAnotherRamenDoesNotRideOnTheDish(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        vessel(helper).select(RamenStyles.JIRO);
        vessel(helper).selectOrder(new RamenOrderData("", RamenStyles.JIRO, new int[]{2, 2, 2, 2}));
        vessel(helper).select(RamenStyles.TONKOTSU);
        check(helper, vessel(helper).ramenOrder().form().isEmpty(),
                "choosing another dish kept the old order sheet");
        vessel(helper).selectOrder(new RamenOrderData("", RamenStyles.JIRO, new int[]{2, 2, 2, 2}));
        placeAll(helper, List.of(
                new ItemStack(ModItems.TONKOTSU_BROTH.get()),
                new ItemStack(ModItems.SOY_SAUCE.get()),
                quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE),
                new ItemStack(ModItems.CHASHU.get()),
                new ItemStack(ModCrops.produce("scallion").asItem()),
                new ItemStack(ModItems.RED_GINGER.get())));
        ItemStack ramen = vessel(helper).contents().placedItems().get(0);
        RamenOrderData onDish = ModDataComponents.getRamenOrder(ramen);
        check(helper, onDish == null || onDish.form().isEmpty(), "a jiro order rode on tonkotsu ramen");
        check(helper, vessel(helper).ramenOrder().form().isEmpty(), "the stale order stayed on the bowl");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kaedamaRefusesMismatchedWidthAndUnknownDish(GameTestHelper helper) {
        ItemStack broth = new ItemStack(ModItems.RAMEN_BROTH.get());
        ModDataComponents.setRamenOrder(broth, RamenOrderData.forDish(RamenStyles.TONKOTSU));
        check(helper, BowlAssembly.refill(broth,
                quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.FINE)).isEmpty(),
                "thick noodles rebuilt a thin ramen");

        ModDataComponents.setRamenOrder(broth, RamenOrderData.forDish("rice_to_meet_you:shoyu_ramen"));
        check(helper, BowlAssembly.refill(broth,
                quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE)).isEmpty(),
                "an unregistered ramen id produced a bowl");
        check(helper, RamenStyles.matches(RamenStyles.SHOYU, "rice_to_meet_you:boiled_noodles_medium")
                && !RamenStyles.matches(RamenStyles.SHOYU, "rice_to_meet_you:boiled_noodles_thin"),
                "medium ramen width is wrong");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void legacyBrothWithoutComponentKeepsTheOldNoodleMapping(GameTestHelper helper) {
        ItemStack broth = new ItemStack(ModItems.RAMEN_BROTH.get());
        ItemStack thin = BowlAssembly.refill(broth,
                quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE));
        check(helper, thin.getItem() == ModItems.TONKOTSU_RAMEN.get(),
                "old broth did not map thin noodles to tonkotsu");
        ItemStack thick = BowlAssembly.refill(broth,
                quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.FINE));
        check(helper, thick.getItem() == ModItems.MISO_RAMEN.get(),
                "old broth did not map thick noodles to miso");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allSevenRamenWidthsAreMarkedByStringId(GameTestHelper helper) {
        String[] dishes = {RamenStyles.ICHIRAN, RamenStyles.TONKOTSU, RamenStyles.SHOYU,
                RamenStyles.SHIO, RamenStyles.MISO, RamenStyles.TSUKEMEN, RamenStyles.JIRO};
        String[] widths = {RamenStyles.THIN, RamenStyles.THIN, RamenStyles.MEDIUM,
                RamenStyles.MEDIUM, RamenStyles.THICK, RamenStyles.THICK, RamenStyles.THICK};
        for (int i = 0; i < dishes.length; i++) {
            String noodleId = "rice_to_meet_you:boiled_noodles_" + widths[i];
            check(helper, RamenStyles.matches(dishes[i], noodleId), "wrong width for " + dishes[i]);
            check(helper, !RamenStyles.matches(dishes[i],
                    widths[i].equals(RamenStyles.THICK) ? "rice_to_meet_you:boiled_noodles_thin"
                            : "rice_to_meet_you:boiled_noodles_thick"), "width accepted both ways for " + dishes[i]);
            ItemStack broth = new ItemStack(ModItems.RAMEN_BROTH.get());
            ModDataComponents.setRamenOrder(broth, RamenOrderData.forDish(dishes[i]));
            ItemStack noodles = switch (widths[i]) {
                case RamenStyles.THIN -> quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE);
                case RamenStyles.MEDIUM -> quality(ModItems.BOILED_NOODLES_MEDIUM.get(), Quality.FINE);
                case RamenStyles.THICK -> quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.FINE);
                default -> ItemStack.EMPTY;
            };
            ItemStack result = BowlAssembly.refill(broth, noodles);
            check(helper, !result.isEmpty() && RamenStyles.isRamen(BowlAssembly.idOf(result))
                    && BowlAssembly.idOf(result).equals(dishes[i]),
                    "kaedama did not restore " + dishes[i]);
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tonkotsuRamenAssemblesAndKaedamaRefillsTheBroth(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        placeAll(helper, List.of(
                new ItemStack(ModItems.TONKOTSU_BROTH.get()),
                new ItemStack(ModItems.SOY_SAUCE.get()),
                quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.SUPERB),
                new ItemStack(ModItems.CHASHU.get()),
                new ItemStack(ModCrops.produce("scallion").asItem()),
                new ItemStack(ModItems.RED_GINGER.get())));
        VesselBlockEntity vessel = vessel(helper);
        check(helper, vessel.contents().count() == 1, "the bowl did not assemble into one dish");
        ItemStack ramen = vessel.contents().placedItems().get(0);
        check(helper, ramen.getItem() == ModItems.TONKOTSU_RAMEN.get(), "the bowl is not tonkotsu ramen");
        check(helper, ModDataComponents.getQuality(ramen) == Quality.SUPERB,
                "ramen did not take the noodle quality");

        eat(helper);
        check(helper, helper.getBlockState(VESSEL).is(ModBlocks.DONBURI.get()), "the bowl was lost");
        check(helper, brothOnly(vessel), "the soup did not remain after eating the noodles");

        place(helper, quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE), 0);
        ItemStack refilled = vessel.contents().placedItems().get(0);
        check(helper, refilled.getItem() == ModItems.TONKOTSU_RAMEN.get(), "kaedama did not rebuild ramen");
        check(helper, ModDataComponents.getQuality(refilled) == Quality.FINE,
                "kaedama did not take the new noodle quality");
        eat(helper);
        check(helper, brothOnly(vessel), "the second bowl of noodles did not leave the soup");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void misoRamenUsesThickNoodles(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        placeAll(helper, List.of(
                new ItemStack(ModItems.TONKOTSU_BROTH.get()),
                new ItemStack(ModItems.MISO.get()),
                quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.SUPERB),
                new ItemStack(ModItems.BEAN_SPROUTS.get()),
                new ItemStack(ModCrops.produce("cabbage").asItem()),
                new ItemStack(ModItems.CHASHU.get())));
        VesselBlockEntity vessel = vessel(helper);
        check(helper, vessel.contents().count() == 1
                && vessel.contents().placedItems().get(0).getItem() == ModItems.MISO_RAMEN.get(),
                "thick noodles did not make miso ramen");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void burntTempuraMakesBurntTendon(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        placeAll(helper, List.of(
                new ItemStack(ModItems.COOKED_RICE.get()),
                quality(ModItems.SHRIMP_TEMPURA.get(), Quality.POOR),
                quality(ModItems.SQUID_TEMPURA.get(), Quality.SUPERB),
                quality(ModItems.PUMPKIN_TEMPURA.get(), Quality.SUPERB),
                new ItemStack(ModItems.TSUYU.get())));
        VesselBlockEntity vessel = vessel(helper);
        ItemStack tendon = vessel.contents().placedItems().get(0);
        check(helper, vessel.contents().count() == 1
                && tendon.getItem() == ModItems.TEMPURA_DON.get(),
                "a burnt tempura did not make a burnt tendon");
        check(helper, ModDataComponents.getQuality(tendon) == Quality.POOR,
                "tendon did not take the lowest part quality");
        eat(helper);
        check(helper, helper.getBlockState(VESSEL).is(ModBlocks.DONBURI.get()), "the tendon bowl was removed");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unadonIsPlacedInTheDonburiAndTheBowlReturns(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        placeAll(helper, List.of(
                new ItemStack(ModItems.COOKED_RICE.get()),
                quality(ModItems.KABAYAKI.get(), Quality.SUPERB)));
        VesselBlockEntity vessel = vessel(helper);
        ItemStack unadon = vessel.contents().placedItems().get(0);
        check(helper, vessel.contents().count() == 1 && unadon.getItem() == ModItems.UNADON.get(),
                "rice and kabayaki placed in the donburi did not make unadon");
        check(helper, ModDataComponents.getQuality(unadon) == Quality.SUPERB,
                "unadon did not take the kabayaki quality");
        eat(helper);
        check(helper, helper.getBlockState(VESSEL).is(ModBlocks.DONBURI.get()), "the unadon bowl was removed");
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plateDishesCanBeServedAndEaten(GameTestHelper helper) {
        for (Item dish : List.of(ModItems.SHRIMP_TEMPURA.get(), ModItems.YAKITORI_MOMO.get(),
                ModItems.SALT_GRILLED_SALMON.get())) {
            helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
            place(helper, quality(dish, Quality.FINE), 0);
            VesselBlockEntity vessel = vessel(helper);
            check(helper, vessel.contents().count() == 1, "the plate did not hold the dish");
            eat(helper);
            check(helper, helper.getBlockState(VESSEL).is(ModBlocks.PLATE.get()), "the plate was removed");
        }
        done(helper);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placingFromAStackPutsOnlyOneOnTheVessel(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        ItemStack hand = quality(ModItems.YAKITORI_MOMO.get(), Quality.FINE);
        hand.setCount(5);
        place(helper, hand, 0);
        VesselBlockEntity vessel = vessel(helper);
        check(helper, hand.getCount() == 4, "placing did not take exactly one from the hand: " + hand.getCount());
        check(helper, vessel.contents().count() == 1 && vessel.contents().placedItems().get(0).getCount() == 1,
                "the plate holds more than one item after placing from a stack");
        done(helper);
    }

    private static boolean brothOnly(VesselBlockEntity vessel) {
        return vessel.contents().count() == 1
                && vessel.contents().placedItems().get(0).getItem() == ModItems.RAMEN_BROTH.get();
    }

    private static VesselBlockEntity vessel(GameTestHelper helper) {
        return helper.getBlockEntity(VESSEL);
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static void placeAll(GameTestHelper helper, List<ItemStack> stacks) {
        for (int i = 0; i < stacks.size(); i++) {
            place(helper, stacks.get(i), i);
        }
    }

    private static void place(GameTestHelper helper, ItemStack stack, int index) {
        BlockPos abs = helper.absolutePos(VESSEL);
        int column = index % 3;
        int row = index / 3;
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + (column + 0.5D) / 3.0D,
                abs.getY() + 1.0D, abs.getZ() + (row + 0.5D) / 3.0D), Direction.UP, abs, false);
        Player player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(helper, helper.getBlockState(VESSEL).useItemOn(stack, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the bowl refused an ingredient");
    }

    private static void eat(GameTestHelper helper) {
        VesselBlockEntity v = vessel(helper);
        int bites = 1;
        if (v != null && !v.contents().placedItems().isEmpty()) {
            bites = Math.max(1, com.kuronami.ricetomeetyou.dish.DishPortions.maxPortionsOn(
                    v.definition().id(), v.contents().placedItems().get(0)));
        }
        Player player = player(helper);
        for (int b = 0; b < bites; b++) {
            check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), player, hit(helper))
                    == InteractionResult.SUCCESS, "the bowl refused to serve a dish on bite " + (b + 1));
        }
    }

    private static DeviceBlockEntity ikaShiozukeBarrel(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(POS);
        port(helper).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SQUID_GUTS.get()), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.RAW_SQUID.get()), false);
        port(helper).insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(ModItems.SALT.get()), false);
        return device;
    }

    private static DeviceBlockEntity heatDevice(GameTestHelper helper, Block block) {
        helper.setBlock(POS, block.defaultBlockState());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        return helper.getBlockEntity(POS);
    }

    private static void finish(DeviceBlockEntity device, Player player, CheckOutcome... outcomes) {
        WorkRecordManager.complete(player.getUUID(), Vec3.atCenterOf(device.getBlockPos()),
                device.getBlockPos(), List.of(outcomes), device);
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
    }

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static IItemHandler port(GameTestHelper helper) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, items != null, "no item port on the device");
        return items;
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static void done(GameTestHelper helper) {
        WaitTime.setSpeedMultiplierOverride(null);
        WorkRecordManager.discard(UUID.fromString("00000000-0000-0000-0000-000000000001"), POS);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
