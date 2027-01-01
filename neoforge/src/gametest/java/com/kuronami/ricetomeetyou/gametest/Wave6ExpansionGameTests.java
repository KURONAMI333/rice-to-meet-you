package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.GrillBlock;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishTooltip;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.W100Dishes;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankWaterLayout;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModCreativeTab;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMobEffects;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Wave 6（Pre-1.0.0 Grand Expansion）のバニラ単体環境 GameTest。
 * 1) 11 本の compat/* 類型タグがバニラ単体で厳密に 0 要素、隠し 11 品が 100% locked かつ Creative Tab 露出 0。
 * 2) バニラ幻想和食 12 品の調理・土鍋盛付・実食効果（コーラス大福ワープなし、琥珀糖デバフ浄化、ずんだ餅 PURUPUU 等）。
 */
@GameTestHolder("rice_to_meet_you")
public class Wave6ExpansionGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaStandaloneHidesAllElevenCompatDishesAndTagsAreEmpty(GameTestHelper helper) {
        HolderLookup.Provider holders = helper.getLevel().registryAccess();
        var itemLookup = holders.lookupOrThrow(Registries.ITEM);

        for (FixedDish compat : W100Dishes.COMPAT) {
            TagKey<Item> tag = CompatDishGate.requiredTag(compat.id());
            check(helper, tag != null, "missing required compat tag for " + compat.id());
            int count = itemLookup.get(tag).map(set -> set.size()).orElse(0);
            check(helper, count == 0,
                    "standalone vanilla compat tag " + tag.location() + " must be empty, got " + count);

            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(compat.id()));
            check(helper, item != Items.AIR, "compat dish not registered: " + compat.id());
            check(helper, !CompatDishGate.isUnlocked(item, holders),
                    "compat dish must be locked in vanilla standalone: " + compat.id());
        }

        List<ItemStack> locked = CompatDishGate.lockedStacks(holders);
        check(helper, locked.size() == 11,
                "expected 11 locked compat dishes in standalone vanilla, got " + locked.size());

        List<Item> tabItems = ModCreativeTab.orderedItems(holders);
        Set<Item> tabSet = tabItems.stream().collect(Collectors.toSet());
        for (FixedDish compat : W100Dishes.COMPAT) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(compat.id()));
            check(helper, !tabSet.contains(item),
                    "locked compat dish leaked into ModCreativeTab.orderedItems: " + compat.id());
        }
        for (FixedDish fantasy : W100Dishes.FANTASY) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(fantasy.id()));
            check(helper, CompatDishGate.isUnlocked(item, holders),
                    "vanilla fantasy dish must be unlocked: " + fantasy.id());
            check(helper, tabSet.contains(item),
                    "vanilla fantasy dish missing from ModCreativeTab.orderedItems: " + fantasy.id());
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chorusDaifukuDoesNotTeleportAndGrantsSlowFalling(GameTestHelper helper) {
        Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 before = eater.position();
        ItemStack stack = dish(ModItems.CHORUS_DAIFUKU.get(), Quality.REGULAR);
        DishEffects.apply(stack, eater);
        check(helper, eater.position().distanceToSqr(before) < 1e-6D,
                "chorus_daifuku unexpectedly teleported player");
        check(helper, eater.hasEffect(ModMobEffects.daifuku()), "chorus_daifuku did not grant DAIFUKU");
        check(helper, eater.hasEffect(MobEffects.SLOW_FALLING), "chorus_daifuku did not grant SLOW_FALLING");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ghastTearKohakutoCleansesHarmfulEffectsAndGrantsRegenII(GameTestHelper helper) {
        Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
        eater.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 1));
        eater.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 0));
        eater.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));

        ItemStack stack = dish(ModItems.GHAST_TEAR_KOHAKUTO.get(), Quality.REGULAR);
        DishEffects.apply(stack, eater);

        check(helper, !eater.hasEffect(MobEffects.POISON), "ghast_tear_kohakuto did not cleanse POISON");
        check(helper, !eater.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "ghast_tear_kohakuto did not cleanse SLOWNESS");
        check(helper, eater.hasEffect(MobEffects.NIGHT_VISION), "ghast_tear_kohakuto wrongly stripped beneficial effect");
        check(helper, eater.hasEffect(ModMobEffects.cleansing()), "ghast_tear_kohakuto did not grant CLEANSING");
        MobEffectInstance regen = eater.getEffect(MobEffects.REGENERATION);
        check(helper, regen != null && regen.getAmplifier() >= 1,
                "ghast_tear_kohakuto did not grant REGENERATION II");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fantasyDishesApplyExpectedWashokuAndVanillaEffects(GameTestHelper helper) {
        // Slime Zunda Mochi -> PURUPUU + JUMP
        Player slimeEater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.SLIME_ZUNDA_MOCHI.get(), Quality.REGULAR), slimeEater);
        check(helper, slimeEater.hasEffect(ModMobEffects.purupuu()), "slime_zunda_mochi missing PURUPUU");
        check(helper, slimeEater.hasEffect(MobEffects.JUMP), "slime_zunda_mochi missing JUMP");

        // Blaze Spicy Ramen -> KARAKUCHI + FIRE_RESISTANCE + DAMAGE_BOOST
        Player blazeEater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.BLAZE_SPICY_RAMEN.get(), Quality.REGULAR), blazeEater);
        check(helper, blazeEater.hasEffect(ModMobEffects.karakuchi()), "blaze_spicy_ramen missing KARAKUCHI");
        check(helper, blazeEater.hasEffect(MobEffects.FIRE_RESISTANCE), "blaze_spicy_ramen missing FIRE_RESISTANCE");
        check(helper, blazeEater.hasEffect(MobEffects.DAMAGE_BOOST), "blaze_spicy_ramen missing DAMAGE_BOOST");

        // Sculk Black-Sesame Tantanmen -> WASABI + NIGHT_VISION
        Player sculkEater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.SCULK_BLACK_SESAME_TANTANMEN.get(), Quality.REGULAR), sculkEater);
        check(helper, sculkEater.hasEffect(ModMobEffects.wasabi()), "sculk tantanmen missing WASABI");
        check(helper, sculkEater.hasEffect(MobEffects.NIGHT_VISION), "sculk tantanmen missing NIGHT_VISION");

        // Golden Apple Anmitsu -> DAIFUKU + ABSORPTION II + REGENERATION
        Player appleEater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.GOLDEN_APPLE_ANMITSU.get(), Quality.REGULAR), appleEater);
        check(helper, appleEater.hasEffect(ModMobEffects.daifuku()), "golden_apple_anmitsu missing DAIFUKU");
        MobEffectInstance abs = appleEater.getEffect(MobEffects.ABSORPTION);
        check(helper, abs != null && abs.getAmplifier() >= 1, "golden_apple_anmitsu missing ABSORPTION II");
        check(helper, appleEater.hasEffect(MobEffects.REGENERATION), "golden_apple_anmitsu missing REGENERATION");

        // Glow Squid Okizuke -> MIGRATION + NIGHT_VISION + WATER_BREATHING
        Player squidEater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.GLOW_SQUID_OKIZUKE.get(), Quality.REGULAR), squidEater);
        check(helper, squidEater.hasEffect(ModMobEffects.migration()), "glow_squid_okizuke missing MIGRATION");
        check(helper, squidEater.hasEffect(MobEffects.NIGHT_VISION), "glow_squid_okizuke missing NIGHT_VISION");
        check(helper, squidEater.hasEffect(MobEffects.WATER_BREATHING), "glow_squid_okizuke missing WATER_BREATHING");

        // Poor quality grants zero vanilla bonus effects and does not cleanse
        Player poorEater = helper.makeMockPlayer(GameType.SURVIVAL);
        poorEater.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 0));
        DishEffects.apply(dish(ModItems.GHAST_TEAR_KOHAKUTO.get(), Quality.POOR), poorEater);
        check(helper, poorEater.hasEffect(MobEffects.POISON), "POOR kohakuto must not cleanse");
        check(helper, !poorEater.hasEffect(MobEffects.REGENERATION), "POOR kohakuto must not grant regen");

        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fantasyPotRecipeAndDonabeServingWork(GameTestHelper helper) {
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(POS, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity pot = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);

        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        IFluidHandler fluids = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null && fluids != null, "missing capabilities on pot");

        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.BLAZE_POWDER, 1), false);
        items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.BOILED_NOODLES_MEDIUM.get(), 1), false);
        items.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("chili").asItem(), 1), false);
        fluids.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);

        WaitTime.setSpeedMultiplierOverride(40.0D);
        try {
            for (int i = 0; i < 40; i++) {
                pot.serverTick();
            }
            check(helper, pot.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.BLAZE_SPICY_RAMEN.get()),
                    "pot did not cook blaze_spicy_ramen, output=" + pot.stackInSlot(DeviceBlockEntity.OUTPUT));
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }

        // New donabe dishes are accepted by Donabe vessel
        check(helper, VesselCatalog.acceptsItem("donabe", "rice_to_meet_you:magma_braised_pork"),
                "donabe must accept magma_braised_pork");
        check(helper, VesselCatalog.acceptsItem("donabe", "rice_to_meet_you:nether_wart_yakuzen_nabe"),
                "donabe must accept nether_wart_yakuzen_nabe");
        check(helper, VesselCatalog.acceptsItem("donabe", "rice_to_meet_you:botan_nabe"),
                "donabe must accept botan_nabe");
        check(helper, VesselCatalog.acceptsItem("donabe", "rice_to_meet_you:wagyu_wine_doteni"),
                "donabe must accept wagyu_wine_doteni");

        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity donabe = helper.getBlockEntity(POS);
        donabe.contents().cellsForPersistence().put(0, new ItemStack(ModItems.MAGMA_BRAISED_PORK.get()));
        check(helper, donabe.contents().count() == 1, "donabe failed to hold magma_braised_pork");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerReadyForHandWorkAndEmptyHandStartsLift(GameTestHelper helper) {
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(POS, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity fryer = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 1.5D);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        // 1) breaded_shrimp -> ebi_fry
        fryer.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.BREADED_SHRIMP.get(), 1), false);
        check(helper, fryer.isMissingFluidForMatchedInputs(), "fryer without oil must report missing fluid");
        check(helper, !fryer.isReadyForHandWork(), "fryer without oil must not be ready for hand work");

        int filled = fryer.fillFluid(DeviceBlockEntity.OIL_ID, DeviceBlockEntity.BUCKET_AMOUNT, false);
        check(helper, filled == DeviceBlockEntity.BUCKET_AMOUNT, "fryer failed to accept 1000mB soybean_oil");
        check(helper, !fryer.isMissingFluidForMatchedInputs(), "fryer with oil must not report missing fluid");
        check(helper, fryer.isReadyForHandWork(), "heated fryer with oil + breaded_shrimp must be ready for hand work");

        HandWorkType[] startedType = new HandWorkType[1];
        WorkRecordManager.StartListener prevListener = WorkRecordManager.getStartListener();
        WorkRecordManager.setStartListener(info -> {
            if (info.pos().equals(abs)) {
                startedType[0] = info.type();
            }
            if (prevListener != null) {
                prevListener.onWorkStarted(info);
            }
        });
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            InteractionResult res = helper.getLevel().getBlockState(abs)
                    .useWithoutItem(helper.getLevel(), player, hit);
            check(helper, res == InteractionResult.SUCCESS, "empty-hand right-click on ready fryer must succeed, got " + res);
            check(helper, startedType[0] == HandWorkType.LIFT, "fryer hand work must start LIFT, got " + startedType[0]);
            check(helper, fryer.completeHoldWork(player.getUUID(), player.position()),
                    "completing fryer LIFT hold work must succeed");
            fryer.serverTick();
            check(helper, fryer.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.EBI_FRY.get()),
                    "fryer output expected ebi_fry, got " + fryer.stackInSlot(DeviceBlockEntity.OUTPUT));

            // 2) dusted_tofu -> fried_agedashi_tofu
            fryer.extractItem(DeviceBlockEntity.OUTPUT, 64, false);
            startedType[0] = null;
            fryer.fillFluid(DeviceBlockEntity.OIL_ID, DeviceBlockEntity.BUCKET_AMOUNT, false);
            fryer.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.DUSTED_TOFU.get(), 1), false);
            check(helper, fryer.isReadyForHandWork(), "heated fryer with oil + dusted_tofu must be ready for hand work");
            InteractionResult res2 = helper.getLevel().getBlockState(abs)
                    .useWithoutItem(helper.getLevel(), player, hit);
            check(helper, res2 == InteractionResult.SUCCESS, "empty-hand right-click on ready fryer (tofu) must succeed");
            check(helper, startedType[0] == HandWorkType.LIFT, "fryer tofu hand work must start LIFT");
            check(helper, fryer.completeHoldWork(player.getUUID(), player.position()),
                    "completing fryer tofu LIFT hold work must succeed");
            fryer.serverTick();
            check(helper, fryer.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.FRIED_AGEDASHI_TOFU.get()),
                    "fryer output expected fried_agedashi_tofu, got " + fryer.stackInSlot(DeviceBlockEntity.OUTPUT));
        } finally {
            WorkRecordManager.setStartListener(prevListener);
            WorkRecordManager.discard(player.getUUID(), helper.getLevel().dimension(), abs);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankFullBucketDoesNotPullExistingFish(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FISH_TANK.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), abs);
        FishTankBlockEntity.addWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, false);
        FishTankBlockEntity tank = cluster.get(0);
        for (int i = 0; i < 4; i++) {
            ItemStack liveOctopus = LiveFish.fishFromBucket(new ItemStack(ModItems.OCTOPUS_BUCKET.get()));
            check(helper, FishTankBlockEntity.canHold(cluster, liveOctopus), "tank should accept octopus #" + i);
            tank.addFish(liveOctopus);
        }
        check(helper, FishTankBlockEntity.fishCount(cluster) == 4, "tank should hold 4/4 fish");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack fifth = new ItemStack(ModItems.SHRIMP_BUCKET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, fifth);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                .useItemOn(fifth, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, res == ItemInteractionResult.CONSUME,
                "full fish tank must return CONSUME on 5th fish bucket, got " + res);
        check(helper, player.getMainHandItem().is(ModItems.SHRIMP_BUCKET.get()) && player.getMainHandItem().getCount() == 1,
                "5th shrimp_bucket must remain unconsumed");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 4,
                "full fish tank must keep 4/4 fish without extracting existing fish, got "
                        + FishTankBlockEntity.fishCount(cluster));
        int pulledOctopus = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inv = player.getInventory().getItem(i);
            if (inv.is(ModItems.RAW_OCTOPUS.get())) {
                pulledOctopus += inv.getCount();
            }
        }
        check(helper, pulledOctopus == 0, "existing octopus was wrongly pulled from full tank: " + pulledOctopus);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wrongVesselRejectsDishWithoutConsumingAndDonabeAcceptsIt(GameTestHelper helper) {
        ItemStack magmaPork = new ItemStack(ModItems.MAGMA_BRAISED_PORK.get(), 1);
        check(helper, !DishTooltip.vesselLines(magmaPork).isEmpty(),
                "DishTooltip.vesselLines must return vessel hint for magma_braised_pork");

        // Plate rejects magma_braised_pork without consuming item
        helper.setBlock(POS, ModBlocks.PLATE.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        VesselBlockEntity plate = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, magmaPork);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        ItemInteractionResult plateRes = helper.getLevel().getBlockState(abs)
                .useItemOn(magmaPork, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, plateRes == ItemInteractionResult.CONSUME,
                "wrong vessel (plate) must return CONSUME for donabe dish, got " + plateRes);
        check(helper, player.getMainHandItem().is(ModItems.MAGMA_BRAISED_PORK.get())
                && player.getMainHandItem().getCount() == 1,
                "magma_braised_pork must not be consumed on wrong vessel");
        check(helper, plate.contents().isEmpty(), "plate must remain empty");

        // Open donabe accepts magma_braised_pork
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity donabe = helper.getBlockEntity(POS);
        ItemInteractionResult donabeRes = helper.getLevel().getBlockState(abs)
                .useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, donabeRes == ItemInteractionResult.SUCCESS,
                "open donabe must accept magma_braised_pork, got " + donabeRes);
        check(helper, donabe.contents().count() == 1, "donabe must hold 1 serving of magma_braised_pork");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillLitFollowsHeatSourceBelow(GameTestHelper helper) {
        // 1) Grass below -> unlit (lit=false)
        helper.setBlock(POS.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
        helper.setBlock(POS, ModBlocks.GRILL.get().defaultBlockState());
        DeviceBlockEntity grill = helper.getBlockEntity(POS);
        grill.serverTick();
        check(helper, !helper.getBlockState(POS).getValue(GrillBlock.LIT),
                "grill on grass must be unlit (lit=false)");

        // 2) Lit kamado below -> lit (lit=true)
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        check(helper, helper.getBlockState(POS).getValue(GrillBlock.LIT),
                "grill over lit kamado must become lit immediately via updateShape");

        // 3) Extinguish kamado -> unlit (lit=false)
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, false));
        check(helper, !helper.getBlockState(POS).getValue(GrillBlock.LIT),
                "grill over unlit kamado must return to unlit immediately");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankEmptyBucketWithFishIsBlockedAndKeepsWater(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FISH_TANK.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), abs);
        FishTankBlockEntity.addWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, false);
        ItemStack liveOctopus = LiveFish.fishFromBucket(new ItemStack(ModItems.OCTOPUS_BUCKET.get()));
        cluster.get(0).addFish(liveOctopus);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack emptyBucket = new ItemStack(Items.BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, emptyBucket);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                .useItemOn(emptyBucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, res == ItemInteractionResult.CONSUME,
                "draining fish tank while fish are inside must return CONSUME, got " + res);
        check(helper, player.getMainHandItem().is(Items.BUCKET),
                "empty bucket must remain empty when fish block draining");
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == FishTankWaterLayout.MB_PER_BLOCK,
                "water must not be drained while fish are inside");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1,
                "fish must remain inside tank");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nonWaterDevicesConsumeWaterBucketWithoutSpilling(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(POS);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        for (net.minecraft.world.level.block.Block block : new net.minecraft.world.level.block.Block[]{
                ModBlocks.PAN.get(), ModBlocks.GRILL.get(), ModBlocks.FRYER.get() }) {
            helper.setBlock(POS, block.defaultBlockState());
            ItemStack waterBucket = new ItemStack(Items.WATER_BUCKET);
            player.setItemInHand(InteractionHand.MAIN_HAND, waterBucket);
            ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                    .useItemOn(waterBucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            check(helper, res == ItemInteractionResult.CONSUME,
                    block + " must return CONSUME on water bucket to prevent spilling, got " + res);
            check(helper, player.getMainHandItem().is(Items.WATER_BUCKET),
                    block + " must not consume the water bucket");
            check(helper, helper.getBlockState(POS.above()).isAir(),
                    block + " must not spill water above");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zatakuSunkPlateForwardsWrongVesselConsumeAndValidDish(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos platePos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.ZATAKU.get());
        helper.setBlock(platePos, ModBlocks.PLATE.get().defaultBlockState()
                .setValue(com.kuronami.ricetomeetyou.serving.VesselBlock.SINK, 8));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos absTable = helper.absolutePos(tablePos);
        BlockHitResult tableHit = new BlockHitResult(
                new Vec3(absTable.getX() + 0.5D, absTable.getY() + 0.5D, absTable.getZ() + 0.5D),
                Direction.UP, absTable, false);

        ItemStack ramen = new ItemStack(ModItems.BLAZE_SPICY_RAMEN.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, ramen);
        ItemInteractionResult wrongRes = helper.getLevel().getBlockState(absTable)
                .useItemOn(ramen, helper.getLevel(), player, InteractionHand.MAIN_HAND, tableHit);
        check(helper, wrongRes == ItemInteractionResult.CONSUME,
                "wrong-vessel dish on zataku below sunk plate must return CONSUME, got " + wrongRes);
        check(helper, player.getMainHandItem().is(ModItems.BLAZE_SPICY_RAMEN.get())
                && player.getMainHandItem().getCount() == 1,
                "wrong-vessel ramen must not be consumed");

        ItemStack gyoza = new ItemStack(ModItems.GYOZA.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, gyoza);
        ItemInteractionResult okRes = helper.getLevel().getBlockState(absTable)
                .useItemOn(gyoza, helper.getLevel(), player, InteractionHand.MAIN_HAND, tableHit);
        check(helper, okRes == ItemInteractionResult.SUCCESS,
                "matching plate dish on zataku below sunk plate must succeed, got " + okRes);
        com.kuronami.ricetomeetyou.serving.VesselBlockEntity vessel = helper.getBlockEntity(platePos);
        check(helper, vessel != null && vessel.contents().count() == 1,
                "gyoza must be placed onto the sunk plate above zataku");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankFullWaterReturnsExpandMessageAndConsume(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FISH_TANK.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(POS);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        // 1x1 満水（1000mB）なら収容上限は 4 匹
        ItemStack water = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, water);
        helper.getLevel().getBlockState(abs)
                .useItemOn(water, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);

        for (int i = 0; i < 4; i++) {
            ItemStack octo = new ItemStack(ModItems.OCTOPUS_BUCKET.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, octo);
            ItemInteractionResult r = helper.getLevel().getBlockState(abs)
                    .useItemOn(octo, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            check(helper, r == ItemInteractionResult.SUCCESS, "fish " + i + " should fit in full 1x1 tank");
        }

        // 満水＋満杯状態で 5 匹目を入れようとすると CONSUME で拒否され、バケツは消費されない
        ItemStack fifth = new ItemStack(ModItems.OCTOPUS_BUCKET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, fifth);
        ItemInteractionResult overflow = helper.getLevel().getBlockState(abs)
                .useItemOn(fifth, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, overflow == ItemInteractionResult.CONSUME,
                "5th fish into full-water 1x1 tank must return CONSUME, got " + overflow);
        check(helper, player.getMainHandItem().is(ModItems.OCTOPUS_BUCKET.get()),
                "5th octopus bucket must not be consumed");
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), abs);
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == FishTankBlockEntity.capacityMb(cluster),
                "1x1 tank must remain at full capacity");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 4,
                "fish count must stay at 4");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableBareHandRespectsClosedDonabeAbove(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos donabePos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.PREP_TABLE.get());
        helper.setBlock(donabePos, ModBlocks.DONABE.get().defaultBlockState()
                .setValue(com.kuronami.ricetomeetyou.serving.DonabeBlock.OPEN, true));

        // 料理を 1 つ盛ってから蓋を閉じる
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos absDonabe = helper.absolutePos(donabePos);
        ItemStack pork = new ItemStack(ModItems.MAGMA_BRAISED_PORK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pork);
        helper.getLevel().getBlockState(absDonabe).useItemOn(
                pork, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absDonabe), Direction.UP, absDonabe, false));
        helper.setBlock(donabePos, helper.getBlockState(donabePos)
                .setValue(com.kuronami.ricetomeetyou.serving.DonabeBlock.OPEN, false));

        // 調理台（下のブロック）へ素手右クリックすると、蓋越しに食べずまず蓋が開く
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        BlockPos absTable = helper.absolutePos(tablePos);
        BlockHitResult tableHit = new BlockHitResult(
                new Vec3(absTable.getX() + 0.5D, absTable.getY() + 1.0D, absTable.getZ() + 0.5D),
                Direction.UP, absTable, false);
        InteractionResult res = helper.getLevel().getBlockState(absTable)
                .useWithoutItem(helper.getLevel(), player, tableHit);
        check(helper, res == InteractionResult.SUCCESS,
                "bare-hand click on prep table below closed donabe should open lid, got " + res);
        check(helper, helper.getBlockState(donabePos)
                .getValue(com.kuronami.ricetomeetyou.serving.DonabeBlock.OPEN),
                "closed donabe above prep table must open instead of staying closed");
        com.kuronami.ricetomeetyou.serving.VesselBlockEntity vessel = helper.getBlockEntity(donabePos);
        check(helper, vessel != null && vessel.contents().count() == 1,
                "dish inside closed donabe must NOT be eaten through the closed lid");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fullWaterDevicesConsumeWaterBucketWithoutSpilling(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(POS);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        for (net.minecraft.world.level.block.Block block : new net.minecraft.world.level.block.Block[]{
                ModBlocks.KAMA.get(), ModBlocks.POT.get(), ModBlocks.STEAMER.get() }) {
            helper.setBlock(POS, block.defaultBlockState());
            DeviceBlockEntity be = helper.getBlockEntity(POS);
            check(helper, be != null, "missing DeviceBlockEntity for " + block);
            be.fillWater(be.waterCapacity(), false);

            ItemStack waterBucket = new ItemStack(Items.WATER_BUCKET);
            player.setItemInHand(InteractionHand.MAIN_HAND, waterBucket);
            ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                    .useItemOn(waterBucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            check(helper, res == ItemInteractionResult.CONSUME,
                    "full " + block + " must return CONSUME on water bucket to prevent spilling, got " + res);
            check(helper, player.getMainHandItem().is(Items.WATER_BUCKET),
                    "full " + block + " must not consume the water bucket");
            check(helper, helper.getBlockState(POS.above()).isAir(),
                    "full " + block + " must not spill water above");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselRejectsAirPlacementAndAcceptsGroundOrZataku(GameTestHelper helper) {
        BlockPos absPos = helper.absolutePos(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        // 1) 真下が空気の空中位置では皿・丼・土鍋いずれも設置不可（null）
        helper.setBlock(POS.below(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        var airCtx = new net.minecraft.world.item.context.BlockPlaceContext(
                helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new ItemStack(ModBlocks.PLATE.get()),
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.SOUTH, absPos, false));
        check(helper, ModBlocks.PLATE.get().getStateForPlacement(airCtx) == null,
                "plate getStateForPlacement must return null above air");
        check(helper, ModBlocks.DONBURI.get().getStateForPlacement(airCtx) == null,
                "donburi getStateForPlacement must return null above air");
        check(helper, ModBlocks.DONABE.get().getStateForPlacement(airCtx) == null,
                "donabe getStateForPlacement must return null above air without NPE");

        // 2) 真下が地面（石）なら設置可能・sink=0
        helper.setBlock(POS.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var groundState = ModBlocks.PLATE.get().getStateForPlacement(airCtx);
        check(helper, groundState != null && groundState.getValue(com.kuronami.ricetomeetyou.serving.VesselBlock.SINK) == 0,
                "plate above stone must be placeable with sink=0, got " + groundState);

        // 3) 真下が座卓なら設置可能・sink=8
        helper.setBlock(POS.below(), ModBlocks.ZATAKU.get().defaultBlockState());
        var zatakuState = ModBlocks.DONBURI.get().getStateForPlacement(airCtx);
        check(helper, zatakuState != null && zatakuState.getValue(com.kuronami.ricetomeetyou.serving.VesselBlock.SINK) == 8,
                "donburi above zataku must be placeable with sink=8, got " + zatakuState);
        var donabeZataku = ModBlocks.DONABE.get().getStateForPlacement(airCtx);
        check(helper, donabeZataku != null
                        && donabeZataku.getValue(com.kuronami.ricetomeetyou.serving.VesselBlock.SINK) == 8
                        && !donabeZataku.getValue(DonabeBlock.OPEN),
                "donabe above zataku must be placeable closed with sink=8, got " + donabeZataku);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankZeroWaterUsesNoWaterRejectionMessageAndConsume(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FISH_TANK.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), abs);
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 0, "fresh fish tank must start with 0mB water");
        check(helper, "actionbar.rice_to_meet_you.fish_tank_no_water".equals(
                com.kuronami.ricetomeetyou.gather.FishTankBlock.fishRejectionMessageKey(cluster)),
                "0mB tank must select fish_tank_no_water key");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(ModItems.OCTOPUS_BUCKET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                .useItemOn(bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, res == ItemInteractionResult.CONSUME,
                "fish bucket on 0mB tank must return CONSUME, got " + res);
        check(helper, player.getMainHandItem().is(ModItems.OCTOPUS_BUCKET.get()),
                "fish bucket must not be consumed on 0mB tank");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 0,
                "0mB tank must not accept fish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cookedRiceAndSushiRiceNotifyWrongVesselOnPlateButWorkOnDonburiAndChawan(GameTestHelper helper) {
        check(helper, "donburi".equals(VesselCatalog.preferredVesselIdForDish("rice_to_meet_you:cooked_rice")),
                "preferred vessel for cooked_rice must be donburi");
        check(helper, "donburi".equals(VesselCatalog.preferredVesselIdForDish("rice_to_meet_you:sushi_rice")),
                "preferred vessel for sushi_rice must be donburi");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(POS);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        // 皿へご飯・酢飯をクリックすると CONSUME で案内を出し消費しない
        helper.setBlock(POS, ModBlocks.PLATE.get().defaultBlockState());
        for (Item item : new Item[]{ ModItems.COOKED_RICE.get(), ModItems.SUSHI_RICE.get() }) {
            ItemStack stack = new ItemStack(item, 1);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            ItemInteractionResult res = helper.getLevel().getBlockState(abs)
                    .useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            check(helper, res == ItemInteractionResult.CONSUME,
                    item + " on plate must return CONSUME (wrong vessel guide), got " + res);
            check(helper, player.getMainHandItem().is(item) && player.getMainHandItem().getCount() == 1,
                    item + " must not be consumed on plate");
        }

        // 茶碗へご飯をクリックすると問題なく盛れる
        helper.setBlock(POS, ModBlocks.CHAWAN.get().defaultBlockState());
        ItemStack riceForChawan = new ItemStack(ModItems.COOKED_RICE.get(), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, riceForChawan);
        ItemInteractionResult chawanRes = helper.getLevel().getBlockState(abs)
                .useItemOn(riceForChawan, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, chawanRes == ItemInteractionResult.SUCCESS,
                "cooked_rice on chawan must succeed, got " + chawanRes);

        // 丼へ酢飯をクリックすると問題なく盛れる
        helper.setBlock(POS, ModBlocks.DONBURI.get().defaultBlockState());
        ItemStack sushiForDonburi = new ItemStack(ModItems.SUSHI_RICE.get(), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sushiForDonburi);
        ItemInteractionResult donburiRes = helper.getLevel().getBlockState(abs)
                .useItemOn(sushiForDonburi, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, donburiRes == ItemInteractionResult.SUCCESS,
                "sushi_rice on donburi must succeed, got " + donburiRes);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wave7TabooDishesCookServeAndApplyRegularBuffsWithoutPenalties(GameTestHelper helper) {
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        BlockPos abs = helper.absolutePos(POS);

        // 1) Pot: rotten_flesh + miso + ginger + 500mB water -> 4x zombie_miso_doteni
        helper.setBlock(POS, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity pot = helper.getBlockEntity(POS);
        IItemHandler potItems = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        IFluidHandler potFluids = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        check(helper, potItems != null && potFluids != null, "missing pot capabilities");
        potItems.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.ROTTEN_FLESH, 1), false);
        potItems.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.MISO.get(), 1), false);
        potItems.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("ginger").asItem(), 1), false);
        potFluids.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);

        WaitTime.setSpeedMultiplierOverride(40.0D);
        try {
            for (int i = 0; i < 40; i++) {
                pot.serverTick();
            }
            ItemStack potOut = pot.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, potOut.is(ModItems.ZOMBIE_MISO_DOTENI.get()) && potOut.getCount() == 4,
                    "pot expected 4x zombie_miso_doteni, got " + potOut);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }

        // 2) Grill: rotten_flesh + sauce + garlic -> zombie_charcoal_skewer (hand work)
        helper.setBlock(POS, ModBlocks.GRILL.get().defaultBlockState());
        DeviceBlockEntity grill = helper.getBlockEntity(POS);
        grill.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.ROTTEN_FLESH, 1), false);
        grill.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SAUCE.get(), 1), false);
        grill.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("garlic").asItem(), 1), false);
        check(helper, grill.isReadyForHandWork(), "heated grill must be ready for zombie_charcoal_skewer");
        grill.finish(Quality.REGULAR);
        check(helper, grill.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.ZOMBIE_CHARCOAL_SKEWER.get()),
                "grill expected zombie_charcoal_skewer, got " + grill.stackInSlot(DeviceBlockEntity.OUTPUT));

        // 3) Fryer: poisonous_potato + wheat_flour + 1000mB soybean_oil -> detox_potato_tempura (hand work)
        helper.setBlock(POS, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity fryer = helper.getBlockEntity(POS);
        fryer.fillFluid(DeviceBlockEntity.OIL_ID, DeviceBlockEntity.BUCKET_AMOUNT, false);
        fryer.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.POISONOUS_POTATO, 1), false);
        fryer.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.WHEAT_FLOUR.get(), 1), false);
        check(helper, fryer.isReadyForHandWork(), "heated fryer must be ready for detox_potato_tempura");
        fryer.finish(Quality.REGULAR);
        check(helper, fryer.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.DETOX_POTATO_TEMPURA.get()),
                "fryer expected detox_potato_tempura, got " + fryer.stackInSlot(DeviceBlockEntity.OUTPUT));

        // 4) Pan: spider_eye + soy_sauce + sugar -> spider_eye_kanroni (hand work)
        helper.setBlock(POS, ModBlocks.PAN.get().defaultBlockState());
        DeviceBlockEntity pan = helper.getBlockEntity(POS);
        pan.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.SPIDER_EYE, 1), false);
        pan.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SOY_SAUCE.get(), 1), false);
        pan.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(Items.SUGAR, 1), false);
        check(helper, pan.isReadyForHandWork(), "heated pan must be ready for spider_eye_kanroni");
        pan.finish(Quality.REGULAR);
        check(helper, pan.stackInSlot(DeviceBlockEntity.OUTPUT).is(ModItems.SPIDER_EYE_KANRONI.get()),
                "pan expected spider_eye_kanroni, got " + pan.stackInSlot(DeviceBlockEntity.OUTPUT));

        // Serving acceptance: donabe for doteni, plate for other 3
        check(helper, VesselCatalog.acceptsItem("donabe", "rice_to_meet_you:zombie_miso_doteni"),
                "donabe must accept zombie_miso_doteni");
        check(helper, VesselCatalog.acceptsItem("plate", "rice_to_meet_you:zombie_charcoal_skewer"),
                "plate must accept zombie_charcoal_skewer");
        check(helper, VesselCatalog.acceptsItem("plate", "rice_to_meet_you:detox_potato_tempura"),
                "plate must accept detox_potato_tempura");
        check(helper, VesselCatalog.acceptsItem("plate", "rice_to_meet_you:spider_eye_kanroni"),
                "plate must accept spider_eye_kanroni");

        // Regular eating: full Washoku + vanilla buffs, zero hunger/poison penalty
        Player p1 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.ZOMBIE_MISO_DOTENI.get(), Quality.REGULAR), p1);
        check(helper, p1.hasEffect(ModMobEffects.stout()), "zombie_miso_doteni missing STOUT");
        check(helper, p1.hasEffect(MobEffects.DAMAGE_RESISTANCE), "zombie_miso_doteni missing RESISTANCE");
        check(helper, p1.hasEffect(MobEffects.REGENERATION), "zombie_miso_doteni missing REGENERATION");
        check(helper, !p1.hasEffect(MobEffects.HUNGER) && !p1.hasEffect(MobEffects.POISON),
                "REGULAR zombie_miso_doteni must not apply hunger/poison");

        Player p2 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.ZOMBIE_CHARCOAL_SKEWER.get(), Quality.REGULAR), p2);
        check(helper, p2.hasEffect(ModMobEffects.karakuchi()), "zombie_charcoal_skewer missing KARAKUCHI");
        check(helper, p2.hasEffect(MobEffects.DAMAGE_BOOST), "zombie_charcoal_skewer missing STRENGTH");
        check(helper, p2.hasEffect(MobEffects.MOVEMENT_SPEED), "zombie_charcoal_skewer missing SPEED");
        check(helper, !p2.hasEffect(MobEffects.HUNGER) && !p2.hasEffect(MobEffects.POISON),
                "REGULAR zombie_charcoal_skewer must not apply hunger/poison");

        Player p3 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.DETOX_POTATO_TEMPURA.get(), Quality.REGULAR), p3);
        check(helper, p3.hasEffect(ModMobEffects.koromo()), "detox_potato_tempura missing KOROMO");
        check(helper, p3.hasEffect(MobEffects.DIG_SPEED), "detox_potato_tempura missing HASTE");
        check(helper, p3.hasEffect(MobEffects.ABSORPTION), "detox_potato_tempura missing ABSORPTION");
        check(helper, !p3.hasEffect(MobEffects.POISON) && !p3.hasEffect(MobEffects.HUNGER),
                "REGULAR detox_potato_tempura must not apply poison/hunger");

        Player p4 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.SPIDER_EYE_KANRONI.get(), Quality.REGULAR), p4);
        check(helper, p4.hasEffect(ModMobEffects.poisonBinder()), "spider_eye_kanroni missing POISON_BINDER");
        check(helper, p4.hasEffect(MobEffects.NIGHT_VISION), "spider_eye_kanroni missing NIGHT_VISION");
        check(helper, p4.hasEffect(MobEffects.JUMP), "spider_eye_kanroni missing JUMP_BOOST");
        check(helper, !p4.hasEffect(MobEffects.POISON) && !p4.hasEffect(MobEffects.HUNGER),
                "REGULAR spider_eye_kanroni must not apply poison/hunger");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wave7TabooDishesPoorQualityAppliesOriginalPenaltiesAndNoBuffs(GameTestHelper helper) {
        Player p1 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.ZOMBIE_MISO_DOTENI.get(), Quality.POOR), p1);
        check(helper, p1.hasEffect(MobEffects.HUNGER), "POOR zombie_miso_doteni must apply HUNGER");
        check(helper, !p1.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !p1.hasEffect(ModMobEffects.stout()),
                "POOR zombie_miso_doteni must grant zero buffs");

        Player p2 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.ZOMBIE_CHARCOAL_SKEWER.get(), Quality.POOR), p2);
        check(helper, p2.hasEffect(MobEffects.HUNGER), "POOR zombie_charcoal_skewer must apply HUNGER");
        check(helper, !p2.hasEffect(MobEffects.DAMAGE_BOOST) && !p2.hasEffect(ModMobEffects.karakuchi()),
                "POOR zombie_charcoal_skewer must grant zero buffs");

        Player p3 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.DETOX_POTATO_TEMPURA.get(), Quality.POOR), p3);
        check(helper, p3.hasEffect(MobEffects.POISON), "POOR detox_potato_tempura must apply POISON");
        check(helper, !p3.hasEffect(MobEffects.DIG_SPEED) && !p3.hasEffect(ModMobEffects.koromo()),
                "POOR detox_potato_tempura must grant zero buffs");

        Player p4 = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(dish(ModItems.SPIDER_EYE_KANRONI.get(), Quality.POOR), p4);
        check(helper, p4.hasEffect(MobEffects.POISON), "POOR spider_eye_kanroni must apply POISON");
        check(helper, !p4.hasEffect(MobEffects.NIGHT_VISION) && !p4.hasEffect(ModMobEffects.poisonBinder()),
                "POOR spider_eye_kanroni must grant zero buffs");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wave8MusicDiscPlaysInJukeboxOutputsComparator12AndEjectsCleanly(GameTestHelper helper) {
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.JUKEBOX.defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack disc = new ItemStack(ModItems.MUSIC_DISC_RICE_TO_MEET_YOU.get(), 1);
        check(helper, disc.is(net.minecraft.tags.ItemTags.CREEPER_DROP_MUSIC_DISCS),
                "music_disc_rice_to_meet_you must be tagged in minecraft:creeper_drop_music_discs");
        player.setItemInHand(InteractionHand.MAIN_HAND, disc);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        ItemInteractionResult insertRes = helper.getLevel().getBlockState(abs)
                .useItemOn(disc, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, insertRes.consumesAction(),
                "jukebox must accept music_disc_rice_to_meet_you, got " + insertRes);
        check(helper, player.getMainHandItem().isEmpty(),
                "music disc must be consumed from player hand when inserted");

        net.minecraft.world.level.block.state.BlockState playingState = helper.getLevel().getBlockState(abs);
        check(helper, playingState.getValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD),
                "jukebox HAS_RECORD must be true after inserting disc");
        net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox = helper.getBlockEntity(POS);
        check(helper, jukebox.getTheItem().is(ModItems.MUSIC_DISC_RICE_TO_MEET_YOU.get()),
                "jukebox must store music_disc_rice_to_meet_you");
        check(helper, jukebox.getComparatorOutput() == 12,
                "jukebox comparator output must be 12, got " + jukebox.getComparatorOutput());
        check(helper, playingState.getAnalogOutputSignal(helper.getLevel(), abs) == 12,
                "jukebox block analog output signal must be 12");

        // Eject disc by empty-hand interaction and verify dropped item entity is our disc
        net.minecraft.world.InteractionResult ejectRes = playingState.useWithoutItem(
                helper.getLevel(), player, hit);
        check(helper, ejectRes.consumesAction(), "empty-hand click must eject disc from jukebox");
        check(helper, !helper.getLevel().getBlockState(abs)
                .getValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD),
                "jukebox HAS_RECORD must become false after eject");
        check(helper, jukebox.getTheItem().isEmpty(), "jukebox item must be empty after eject");
        java.util.List<net.minecraft.world.entity.item.ItemEntity> drops = helper.getLevel().getEntitiesOfClass(
                net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(abs).inflate(2.0D),
                e -> e.getItem().is(ModItems.MUSIC_DISC_RICE_TO_MEET_YOU.get()));
        check(helper, !drops.isEmpty(), "ejecting jukebox must return music_disc_rice_to_meet_you item");
        helper.succeed();
    }

    private static ItemStack dish(Item item, Quality quality) {
        ItemStack stack = new ItemStack(item);
        ModDataComponents.setQuality(stack, quality);
        return stack;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
