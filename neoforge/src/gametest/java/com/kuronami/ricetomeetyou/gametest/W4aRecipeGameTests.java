package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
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

@GameTestHolder("rice_to_meet_you")
public class W4aRecipeGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final String MOD = "rice_to_meet_you";

    private static final String[] RECIPE_IDS = {
            "kamado/cooked_rice", "kamado/salt",
            "fermentation/sake", "fermentation/vinegar", "fermentation/bean_sprouts",
            "fermentation/soy_sauce", "fermentation/miso", "fermentation/red_ginger",
            "sushi_mixing/sushi_rice",
            "grinding/wheat_flour", "grinding/rice_flour", "grinding/matcha_powder", "grinding/soybean_oil",
            "drying/dried_soybean", "drying/nori", "drying/tea_leaves",
            "pot/dashi", "pot/tsuyu", "pot/sauce",
            "pot/tonkotsu_broth", "pot/chashu", "pot/adzuki_paste",
            "steaming/steamed_glutinous_rice", "steaming/steamed_tea",
            "pounding/mochi", "grill/grilled_salmon", "fryer/fried_tofu"
    };

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyW4aRecipeLoadsFromTheRegistry(GameTestHelper helper) {
        for (String path : RECIPE_IDS) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD, path);
            var found = helper.getLevel().getRecipeManager().byKey(id);
            check(helper, found.isPresent(), "recipe is missing from the registry: " + id);
            DeviceRecipe recipe = (DeviceRecipe) found.get().value();
            check(helper, recipe.result().getItem() != Items.AIR, "recipe has no result: " + id);
        }
        DeviceRecipe dashi = byKey(helper, "pot/dashi");
        check(helper, dashi.result().getCount() == 8, "dashi is not one batch of several bowls");
        check(helper, dashi.ingredients().get(0).test(new ItemStack(Items.DRIED_KELP)),
                "dashi does not accept vanilla dried kelp");
        DeviceRecipe friedTofu = byKey(helper, "fryer/fried_tofu");
        check(helper, friedTofu.fluid().toString().equals(MOD + ":soybean_oil"),
                "fryer recipe liquid data does not point at soybean oil");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyRecipeFitsInTheDeviceInputSlots(GameTestHelper helper) {
        int checked = 0;
        for (RecipeType<?> rawType : BuiltInRegistries.RECIPE_TYPE) {
            ResourceLocation typeId = BuiltInRegistries.RECIPE_TYPE.getKey(rawType);
            if (!MOD.equals(typeId.getNamespace())) {
                continue;
            }
            if ("prep_table".equals(typeId.getPath()) || "grip".equals(typeId.getPath())) {
                continue;
            }
            @SuppressWarnings("unchecked")
            RecipeType<DeviceRecipe> type = (RecipeType<DeviceRecipe>) rawType;
            for (RecipeHolder<DeviceRecipe> holder : helper.getLevel().getRecipeManager().getAllRecipesFor(type)) {
                DeviceRecipe recipe = holder.value();
                check(helper, recipe.ingredients().size() <= DeviceBlockEntity.INPUT_C + 1,
                        "recipe has more ingredients than the device has input slots: " + holder.id());
                check(helper, !recipe.ingredients().isEmpty() || recipe.water() >= 1,
                        "recipe has neither ingredients nor liquid: " + holder.id());
                checked++;
            }
        }
        check(helper, checked >= RECIPE_IDS.length, "not all device recipes were checked: " + checked);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kamadoBoilsWaterDownToSaltWithoutAnyMaterial(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.KAMA.get());
        DeviceRecipe salt = byKey(helper, "kamado/salt");
        check(helper, salt.ingredients().isEmpty(), "the salt recipe still needs a material");
        check(helper, salt.water() >= 1, "the salt recipe has no liquid");

        fillByBucket(helper, abs);
        check(helper, device.waterAmount() == DeviceBlockEntity.BUCKET_AMOUNT,
                "the water bucket did not fill the kama");
        check(helper, salt.matches(net.minecraft.world.item.crafting.CraftingInput.of(3, 1,
                        List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY)), helper.getLevel()),
                "the salt recipe does not match an empty kama");
        check(helper, device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty()
                        && device.stackInSlot(DeviceBlockEntity.INPUT_B).isEmpty()
                        && device.stackInSlot(DeviceBlockEntity.INPUT_C).isEmpty(),
                "boiling water left a material in the kama");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "salt appeared without a heat source");
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.SALT.get(),
                    "kama did not boil water down to salt (water=" + device.waterAmount()
                            + ", fluid=" + device.fluidId()
                            + ", heat=" + device.hasHeatSource()
                            + ", recipe=" + (device.currentRecipe() == null ? "none"
                                    : device.currentRecipe().result().getItem())
                            + ", progress=" + device.progress() + ")");
            check(helper, salt.byproduct().getItem() == ModItems.NIGARI.get(),
                    "the salt recipe has no nigari byproduct");
            boolean droppedNigari = helper.getLevel().getEntitiesOfClass(
                    net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(abs).inflate(2.0),
                    entity -> entity.getItem().getItem() == ModItems.NIGARI.get()).stream().findAny().isPresent();
            check(helper, droppedNigari, "boiling salt did not drop nigari");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dryingBasketMakesSoybeanFromEdamame(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, POS, ModBlocks.DRYING_BASKET.get());
        ItemStack edamame = new ItemStack(ModCrops.produce("soybean").asItem());
        handler(helper, helper.absolutePos(POS)).insertItem(DeviceBlockEntity.INPUT_A, edamame, false);
        openSky(helper);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 40);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.DRIED_SOYBEAN.get(),
                    "drying basket did not dry edamame into soybean");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dryingBasketMakesNoriFromAmanori(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, POS, ModBlocks.DRYING_BASKET.get());
        handler(helper, helper.absolutePos(POS)).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.AMANORI.get()), false);
        openSky(helper);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 40);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.NORI.get(),
                    "drying basket did not dry amanori into nori");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillGrindsWheatIntoFlour(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT), false);
        Player player = nearPlayer(helper, abs);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                    "stone mill did not start the spin work");
            tick(device, 3);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "wheat flour appeared before the spin work finished");
            check(helper, device.completeHoldWork(player.getUUID(), player.position()), "spin work did not finish");
            tick(device, 15);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.WHEAT_FLOUR.get(),
                    "stone mill did not grind wheat into flour");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fermentationBarrelSproutsSoybeans(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.SHIKOMI_DARU.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.DRIED_SOYBEAN.get()), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 130);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.BEAN_SPROUTS.get(),
                    "soybeans did not sprout in the fermentation barrel");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fermentationBarrelBrewsSoySauceFromThreeMaterials(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.SHIKOMI_DARU.get());
        IItemHandler items = handler(helper, abs);
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.DRIED_SOYBEAN.get()), false).isEmpty(), "soybean was not inserted");
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_B,
                new ItemStack(Items.WHEAT), false).isEmpty(), "wheat was not inserted");
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(ModItems.SALT.get()), false).isEmpty(), "salt was not inserted");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 190);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.SOY_SAUCE.get(),
                    "fermentation barrel did not brew soy sauce from soybean, wheat and salt");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fermentationBarrelBrewsMisoInAnyOrder(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.SHIKOMI_DARU.get());
        IItemHandler items = handler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SALT.get()), false);
        items.insertItem(DeviceBlockEntity.INPUT_B,
                new ItemStack(GametestItems.RICE.get()), false);
        items.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(ModItems.DRIED_SOYBEAN.get()), false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 190);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.MISO.get(),
                    "fermentation barrel did not brew miso from soybean, rice and salt in reverse order");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fermentationBarrelPicklesRedGinger(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.SHIKOMI_DARU.get());
        IItemHandler items = handler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModCrops.produce("ginger").asItem()), false);
        items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.VINEGAR.get()), false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 100);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.RED_GINGER.get(),
                    "fermentation barrel did not pickle red ginger");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potMakesTsuyuFromDashiSoySauceAndSugar(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        IItemHandler items = handler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.DASHI.get()), false);
        items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SOY_SAUCE.get()), false);
        items.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(Items.SUGAR), false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 25);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.TSUYU.get(),
                    "pot did not make tsuyu from dashi, soy sauce and sugar in one step");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersTonkotsuBrothOnHeat(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.POT.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.PORKCHOP), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 30);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "tonkotsu broth appeared without a heat source");
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
            tick(device, 250);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.TONKOTSU_BROTH.get(),
                    "pot did not simmer tonkotsu broth");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void steamerSteamsGlutinousRice(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STEAMER.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModCrops.produce("glutinous_rice").asItem()), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 40);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem()
                    == ModItems.STEAMED_GLUTINOUS_RICE.get(), "steamer did not steam glutinous rice");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mortarPoundsMochiAndCarriesQuality(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.MORTAR.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.STEAMED_GLUTINOUS_RICE.get()), false);
        Player player = nearPlayer(helper, abs);
        check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                "one player could not start pounding mochi");
        check(helper, device.completeSharedWork(player.getUUID(), Vec3.atCenterOf(abs),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT)), "pounding mochi did not finish");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 20);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        ItemStack mochi = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, mochi.getItem() == ModItems.MOCHI.get(), "mortar did not pound mochi");
        check(helper, ModDataComponents.getQuality(mochi) == Quality.SUPERB, "mochi did not carry its quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillTurnsSalmonIntoGrilledSalmon(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.GRILL.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.SALMON), false);
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        Player player = nearPlayer(helper, abs);
        check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                "grill did not start the turn work");
        check(helper, device.completeHoldWork(player.getUUID(), player.position()), "turn work did not finish");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.GRILLED_SALMON.get(),
                    "grill did not turn salmon into grilled salmon");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerAcceptsSoybeanOilAsItsLiquid(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.FRYER.get());
        handler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SOYBEAN_OIL.get()), false);
        ResourceLocation oil = ResourceLocation.fromNamespaceAndPath(MOD, "soybean_oil");
        check(helper, oil.equals(device.acceptedFluid()),
                "fryer does not accept soybean oil as its liquid: " + device.acceptedFluid());
        check(helper, device.fillFluid(oil, 1000, false) == 1000, "soybean oil did not enter the fryer");
        check(helper, device.fluidAmount() == 1000 && oil.equals(device.fluidId()),
                "fryer did not hold the soybean oil");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerPoursSoybeanOilByHandAndFriesBreadedPork(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.FRYER.get());
        Player player = nearPlayer(helper, abs);
        ItemStack oil = new ItemStack(ModItems.SOYBEAN_OIL.get(), 3);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        player.setItemInHand(InteractionHand.MAIN_HAND, oil);
        check(helper, state.useItemOn(oil, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "soybean oil bottle was not accepted by the fryer");
        check(helper, device.fluidAmount() == DeviceBlockEntity.BUCKET_AMOUNT
                        && DeviceBlockEntity.OIL_ID.equals(device.fluidId()),
                "the first oil bottle did not pour 1000 mB of soybean oil");
        check(helper, oil.getCount() == 2, "the first oil bottle was not consumed by one");
        check(helper, allInputSlotsEmpty(device), "the oil bottle went into an item slot");

        player.setItemInHand(InteractionHand.MAIN_HAND, oil);
        check(helper, state.useItemOn(oil, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "the second oil bottle was not accepted by the fryer");
        check(helper, device.fluidAmount() == DeviceBlockEntity.WATER_CAPACITY,
                "the fryer did not fill to 2000 mB");
        check(helper, oil.getCount() == 1, "the second oil bottle was not consumed by one");

        player.setItemInHand(InteractionHand.MAIN_HAND, oil);
        state.useItemOn(oil, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        check(helper, device.fluidAmount() == DeviceBlockEntity.WATER_CAPACITY,
                "a full fryer took more than 2000 mB");
        check(helper, oil.getCount() == 1, "a full fryer consumed the oil bottle");
        check(helper, allInputSlotsEmpty(device), "a full fryer swallowed the oil bottle into an item slot");

        ItemStack breadedPork = new ItemStack(ModItems.BREADED_PORK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, breadedPork);
        check(helper, state.useItemOn(breadedPork, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "the fryer did not take breaded pork");
        check(helper, device.stackInSlot(DeviceBlockEntity.INPUT_A).getItem() == ModItems.BREADED_PORK.get(),
                "breaded pork did not enter the fryer input slot");
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, rightClick(helper, abs, player) == InteractionResult.SUCCESS,
                "the fryer did not start the lift work");
        check(helper, device.completeHoldWork(player.getUUID(), player.position()),
                "the fryer lift work did not finish");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.FRIED_TONKATSU.get(),
                    "the fryer did not fry breaded pork into tonkatsu (fluid=" + device.fluidAmount()
                            + ", fluidId=" + device.fluidId() + ")");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void thirdInputSlotIsSavedAndDropped(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        place(helper, POS, ModBlocks.STONE_MILL.get());
        IItemHandler items = handler(helper, abs);
        check(helper, items.getSlots() == DeviceBlockEntity.SLOTS,
                "the item port does not expose the third input slot");
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_C,
                new ItemStack(Items.COBBLESTONE, 3), false).isEmpty(), "third input slot did not accept an item");
        check(helper, items.insertItem(DeviceBlockEntity.OUTPUT,
                new ItemStack(Items.COBBLESTONE), false).getCount() == 1,
                "the output slot accepted an inserted item");

        DeviceBlockEntity device = helper.getBlockEntity(POS);
        CompoundTag tag = device.getUpdateTag(helper.getLevel().registryAccess());
        ListTag saved = tag.getList("Items", Tag.TAG_COMPOUND);
        check(helper, saved.size() == DeviceBlockEntity.SLOTS, "update tag does not carry every slot");
        check(helper, saved.getCompound(DeviceBlockEntity.INPUT_C).getString("id")
                        .equals(BuiltInRegistries.ITEM.getKey(Items.COBBLESTONE).toString()),
                "update tag does not carry the third input slot");

        helper.getLevel().destroyBlock(abs, true);
        helper.assertItemEntityPresent(Items.COBBLESTONE, POS, 2.0);
        helper.succeed();
    }

    private static DeviceRecipe byKey(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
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

    private static void fillByBucket(GameTestHelper helper, BlockPos abs) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        check(helper, state.useItemOn(bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "water bucket was not accepted by " + helper.getLevel().getBlockState(abs).getBlock());
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                "empty bucket was not returned after pouring water");
    }

    private static void openSky(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        for (BlockPos up = abs.above(); up.getY() < helper.getLevel().getMaxBuildHeight(); up = up.above()) {
            if (!helper.getLevel().getBlockState(up).isAir()) {
                helper.getLevel().setBlock(up, Blocks.AIR.defaultBlockState(), 3);
            }
            if (up.getY() > abs.getY() + 8) {
                break;
            }
        }
    }

    private static Player nearPlayer(GameTestHelper helper, BlockPos abs) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(abs));
        return player;
    }

    private static InteractionResult rightClick(GameTestHelper helper, BlockPos abs, Player player) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        return helper.getLevel().getBlockState(abs).useWithoutItem(helper.getLevel(), player, hit);
    }

    private static boolean allInputSlotsEmpty(DeviceBlockEntity device) {
        for (int slot = DeviceBlockEntity.INPUT_A; slot < DeviceBlockEntity.OUTPUT; slot++) {
            if (!device.stackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerOnUnlitKamadoAcceptsSoybeanOilWithoutBottleDupe(GameTestHelper helper) {
        BlockPos kamadoPos = POS.below();
        helper.setBlock(kamadoPos, ModBlocks.KAMADO.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.FRYER.get());
        Player player = nearPlayer(helper, abs);
        ItemStack oil = new ItemStack(ModItems.SOYBEAN_OIL.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, oil);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        check(helper, helper.getLevel().getBlockState(abs).useItemOn(
                        oil, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "fryer on unlit kamado rejected soybean oil");
        check(helper, device.fluidAmount() == DeviceBlockEntity.BUCKET_AMOUNT
                        && DeviceBlockEntity.OIL_ID.equals(device.fluidId()),
                "fryer on unlit kamado did not store 1000 mB soybean oil");
        check(helper, oil.getCount() == 1, "soybean oil was not consumed on unlit kamado");
        check(helper, player.getInventory().countItem(Items.GLASS_BOTTLE) == 0,
                "bottle-less soybean oil should not duplicate empty glass bottles");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
