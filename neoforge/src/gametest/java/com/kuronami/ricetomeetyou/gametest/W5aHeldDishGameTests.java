package com.kuronami.ricetomeetyou.gametest;

import java.util.Optional;

import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMobEffects;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class W5aHeldDishGameTests {

    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void heldDishCanBeEatenButNotWhenFull(GameTestHelper helper) {
        ItemStack dish = new ItemStack(ModItems.SALT_ONIGIRI.get());
        DishFood.apply(dish);
        verify(helper, dish.has(DataComponents.FOOD), "the dish has no food component");
        Player hungry = mockPlayer(helper, dish, false);
        hungry.getFoodData().setFoodLevel(10);
        InteractionResultHolder<ItemStack> result =
                dish.getItem().use(helper.getLevel(), hungry, InteractionHand.MAIN_HAND);
        verify(helper, result.getResult() == InteractionResult.CONSUME, "a held dish was not eaten");
        verify(helper, hungry.isUsingItem(), "holding the dish did not start the eat animation");

        ItemStack fullDish = new ItemStack(ModItems.SALT_ONIGIRI.get());
        DishFood.apply(fullDish);
        Player full = mockPlayer(helper, fullDish, false);
        full.getFoodData().setFoodLevel(20);
        InteractionResultHolder<ItemStack> blocked =
                fullDish.getItem().use(helper.getLevel(), full, InteractionHand.MAIN_HAND);
        verify(helper, blocked.getResult() == InteractionResult.FAIL, "a full player could eat a dish");
        helper.succeed();
    }

    /** 0.2 で足した料理も手から食べられ、並の出来なら定義の効果が付く（DishEatingEvents 経由）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void addedDishesCanBeEatenFromHandWithEffects(GameTestHelper helper) {
        verifyHeldEating(helper, ModItems.UNADON.get(), Quality.REGULAR, ModMobEffects.doyoNoUshi());
        verifyHeldEating(helper, ModItems.IKA_SHIOZUKE.get(), Quality.REGULAR, ModMobEffects.ink());
        helper.succeed();
    }

    /** 同じ料理でも不出来なら満腹度は戻るが効果は付かない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void addedDishesRestoreHungerWithoutEffectsWhenPoor(GameTestHelper helper) {
        verifyHeldEating(helper, ModItems.UNADON.get(), Quality.POOR, ModMobEffects.doyoNoUshi());
        verifyHeldEating(helper, ModItems.IKA_SHIOZUKE.get(), Quality.POOR, ModMobEffects.ink());
        helper.succeed();
    }

    private static void verifyHeldEating(GameTestHelper helper, Item dishItem, Quality quality,
            Holder<MobEffect> effect) {
        ItemStack dish = new ItemStack(dishItem);
        dish.set(ModDataComponents.QUALITY, new QualityData(quality));
        verify(helper, dish.has(DataComponents.FOOD), "a registered dish had no default food component");
        int before = 2;
        Player player = eatFromHand(helper, dish, before);
        verify(helper, player.getFoodData().getFoodLevel() > before, "eating a held dish did not restore hunger");
        verify(helper, player.hasEffect(effect) == (quality != Quality.POOR),
                "the held dish applied the wrong effect at quality " + quality);
    }

    private static Player eatFromHand(GameTestHelper helper, ItemStack dish, int foodLevel) {
        Player player = mockPlayer(helper, dish, false);
        player.getFoodData().setFoodLevel(foodLevel);
        player.getFoodData().setSaturation(0.0F);
        InteractionResultHolder<ItemStack> result =
                dish.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        verify(helper, result.getResult() == InteractionResult.CONSUME, "a held dish was not eaten");
        for (int i = 0; i < 40 && player.isUsingItem(); i++) {
            player.tick();
        }
        verify(helper, !player.isUsingItem(), "eating the held dish did not finish");
        return player;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakeCanBeServedAndEatenFromIsshobin(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.ISSHOBIN.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(VESSEL);
        ItemStack sake = new ItemStack(ModItems.SAKE.get());
        sake.set(com.kuronami.ricetomeetyou.register.ModDataComponents.QUALITY,
                new com.kuronami.ricetomeetyou.quality.QualityData(
                        com.kuronami.ricetomeetyou.quality.Quality.FINE));
        Player server = mockPlayer(helper, sake, false);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
        verify(helper, helper.getBlockState(VESSEL).useItemOn(sake, helper.getLevel(), server,
                InteractionHand.MAIN_HAND, hit) == net.minecraft.world.ItemInteractionResult.SUCCESS,
                "sake was not placed in the isshobin");
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "the isshobin did not hold one drink");
        Player drinker = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, com.kuronami.ricetomeetyou.serving.VesselBlock.eatFrom(
                helper.getLevel(), abs, vessel, drinker), "sake was not drunk from the isshobin");
        verify(helper, helper.getBlockState(VESSEL).is(ModBlocks.ISSHOBIN.get()),
                "the isshobin was removed after drinking");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakeRecipeCarriesQualityAndVinegarIgnoresIt(GameTestHelper helper) {
        Optional<RecipeHolder<DeviceRecipe>> sake = recipe(helper,
                ResourceLocation.parse("rice_to_meet_you:fermentation/sake"));
        Optional<RecipeHolder<DeviceRecipe>> vinegar = recipe(helper,
                ResourceLocation.parse("rice_to_meet_you:fermentation/vinegar"));
        verify(helper, sake.isPresent(), "the sake brewing recipe is missing");
        verify(helper, vinegar.isPresent(), "the vinegar recipe is missing");
        verify(helper, sake.get().value().resultCarriesQuality(), "sake did not carry the brewing quality");
        verify(helper, sake.get().value().requiresHandWork(), "sake did not need the oar work");
        verify(helper, !vinegar.get().value().resultCarriesQuality(), "vinegar should not need sake quality");
        helper.succeed();
    }

    /** 器に置けない物（石）は受け付けず、消費もされない（2026-11-23 R1 C → 器ごとの受入品だけに厳格化）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nonFoodIsRejectedByAPlate(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(VESSEL);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        ItemStack stone = new ItemStack(net.minecraft.world.item.Items.STONE);
        Player placer = mockPlayer(helper, stone, false);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 0.1D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
        verify(helper, !com.kuronami.ricetomeetyou.serving.VesselBlock.placeOn(
                helper.getLevel(), abs, vessel, stone, placer, hit), "stone was accepted by the plate");
        verify(helper, vessel.contents().isEmpty(), "stone was left on the plate");
        verify(helper, stone.getCount() == 1, "the stone was consumed by the plate");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, !com.kuronami.ricetomeetyou.serving.VesselBlock.eatFrom(
                helper.getLevel(), abs, vessel, eater), "eating from the empty plate did something");
        verify(helper, eater.getInventory().countItem(net.minecraft.world.item.Items.STONE) == 0,
                "the stone was returned from the plate instead of never being placed");
        helper.succeed();
    }

    private static Optional<RecipeHolder<DeviceRecipe>> recipe(GameTestHelper helper, ResourceLocation id) {
        return helper.getLevel().getRecipeManager().byKey(id)
                .map(holder -> (RecipeHolder<DeviceRecipe>) holder);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
