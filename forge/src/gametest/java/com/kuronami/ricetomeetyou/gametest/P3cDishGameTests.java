package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P3cDishes;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 0.3 の料理26品: 作る→出来→盛る→食べる→効果→器が戻る。替え玉と部品の出来の引き継ぎも見る。 */
@GameTestHolder("rice_to_meet_you")
public class P3cDishGameTests {

    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP3cDishAssemblesServesAndGivesItsEffect(GameTestHelper helper) {
        check(helper, P3cDishes.ALL.size() == 26, "P3-C must register exactly 26 dishes");
        for (FixedDish dish : P3cDishes.ALL) {
            check(helper, DishCatalog.FIXED.contains(dish), dish.id() + " was not registered in the catalog");
            boolean plated = dish == P3cDishes.ZARU_SOBA || dish == P3cDishes.TEN_ZARU;
            String expectedVessel = plated ? "plate" : "donburi";
            var vesselBlock = plated ? ModBlocks.PLATE.get() : ModBlocks.DONBURI.get();
            check(helper, dish.vessel().equals(expectedVessel), dish.id() + " is not served in " + expectedVessel);

            List<ItemStack> parts = parts(dish);
            ItemStack made = BowlAssembly.assemble(dish, parts);
            check(helper, made.getItem() == item(dish.id()), dish.id() + " was not assembled");
            check(helper, ModDataComponents.getQuality(made) == Quality.REGULAR,
                    dish.id() + " did not take the part quality");

            helper.setBlock(VESSEL, vesselBlock.defaultBlockState());
            ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
            place(helper, made, eater);
            check(helper, vessel(helper).contents().count() == 1, dish.id() + " was not served in the vessel");
            eat(helper, eater);
            check(helper, !dish.effects().isEmpty(), dish.id() + " has no effect");
            for (String effectId : dish.effects()) {
                var holder = BuiltInRegistries.MOB_EFFECT.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, new ResourceLocation(effectId)));
                check(helper, holder.isPresent() && eater.hasEffect(holder.get().value()),
                        dish.id() + " did not give " + effectId);
            }
            check(helper, helper.getBlockState(VESSEL).is(vesselBlock),
                    dish.id() + " removed the vessel");
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tempuraNoodlesInheritTheLowestPartQuality(GameTestHelper helper) {
        ItemStack burntShrimp = quality(ModItems.SHRIMP_TEMPURA.get(), Quality.POOR);
        ItemStack burntChikuwa = quality(ModItems.CHIKUWA_TEMPURA.get(), Quality.POOR);
        ItemStack fineNoodles = quality(ModItems.BOILED_SOBA.get(), Quality.FINE);
        ItemStack tsuyu = new ItemStack(ModItems.TSUYU.get());
        for (FixedDish dish : List.of(P3cDishes.TEMPURA_SOBA, P3cDishes.TEN_ZARU)) {
            ItemStack result = BowlAssembly.assemble(dish, dish.ingredients().stream()
                    .map(id -> id.endsWith("shrimp_tempura") ? burntShrimp
                            : id.endsWith("boiled_soba") ? fineNoodles : new ItemStack(item(id)))
                    .toList());
            check(helper, ModDataComponents.getQuality(result) == Quality.POOR,
                    dish.id() + " did not inherit the burnt tempura quality");
            ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
            DishEffects.apply(result, eater);
            check(helper, !eater.hasEffect(Effects.effect(ModMobEffects.bountiful())),
                    dish.id() + " gave an effect from a poor part");
        }
        for (FixedDish dish : List.of(P3cDishes.CHIKUWA_TEN_SOBA, P3cDishes.CHIKUWA_TEN_UDON)) {
            ItemStack result = BowlAssembly.assemble(dish, dish.ingredients().stream()
                    .map(id -> id.endsWith("chikuwa_tempura") ? burntChikuwa
                            : new ItemStack(item(id)))
                    .toList());
            check(helper, ModDataComponents.getQuality(result) == Quality.POOR,
                    dish.id() + " did not inherit the burnt chikuwa quality");
            ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
            DishEffects.apply(result, eater);
            check(helper, !eater.hasEffect(Effects.effect(ModMobEffects.chikuwa())),
                    dish.id() + " gave an effect from a poor part");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void superbP3cDishAddsLipSmackButPoorGivesNoEffect(GameTestHelper helper) {
        com.kuronami.ricetomeetyou.effect.ShitatsuzumiCooldown.clear();
        ServerPlayer superb = ForgeTestSupport.mockServerPlayerInLevel(helper);
        ItemStack dish = new ItemStack(ModItems.KAKE_SOBA.get());
        ModDataComponents.set(dish, ModDataComponents.QUALITY, new QualityData(Quality.SUPERB));
        DishEffects.apply(dish, superb);
        check(helper, superb.hasEffect(Effects.effect(ModMobEffects.tachigui())), "the superb dish lost its own effect");
        check(helper, superb.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION),
                "a superb dish did not add lip smack");

        ServerPlayer poor = ForgeTestSupport.mockServerPlayerInLevel(helper);
        ItemStack poorDish = new ItemStack(ModItems.KAKE_SOBA.get());
        ModDataComponents.set(poorDish, ModDataComponents.QUALITY, new QualityData(Quality.POOR));
        DishEffects.apply(poorDish, poor);
        check(helper, poor.getActiveEffects().isEmpty(), "a poor dish gave an effect or lip smack");
        com.kuronami.ricetomeetyou.effect.ShitatsuzumiCooldown.clear();
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kaedamaRestoresAllFiveNewRamen(GameTestHelper helper) {
        FixedDish[] dishes = { P3cDishes.SHOYU_RAMEN, P3cDishes.SHIO_RAMEN, P3cDishes.TSUKEMEN,
                P3cDishes.ICHIRAN_RAMEN, P3cDishes.JIRO_RAMEN };
        for (FixedDish dish : dishes) {
            ItemStack broth = new ItemStack(ModItems.RAMEN_BROTH.get());
            ModDataComponents.setRamenOrder(broth, RamenOrderData.forDish(dish.id()));
            String width = RamenStyles.widthOfNoodle(dish.ingredients().stream()
                    .filter(id -> id.contains("boiled_noodles_")).findFirst().orElse(""));
            ItemStack noodles = switch (width) {
                case RamenStyles.THIN -> quality(ModItems.BOILED_NOODLES_THIN.get(), Quality.FINE);
                case RamenStyles.MEDIUM -> quality(ModItems.BOILED_NOODLES_MEDIUM.get(), Quality.FINE);
                case RamenStyles.THICK -> quality(ModItems.BOILED_NOODLES_THICK.get(), Quality.FINE);
                default -> ItemStack.EMPTY;
            };
            check(helper, !noodles.isEmpty(), dish.id() + " has no known noodle width");
            ItemStack refilled = BowlAssembly.refill(broth, noodles);
            check(helper, refilled.getItem() == item(dish.id()), "kaedama did not restore " + dish.id());
            check(helper, ModDataComponents.getQuality(refilled) == Quality.FINE,
                    "kaedama lost the noodle quality for " + dish.id());
        }
        helper.succeed();
    }

    private static List<ItemStack> parts(FixedDish dish) {
        List<ItemStack> parts = new ArrayList<>();
        for (String id : dish.ingredients()) {
            parts.add(new ItemStack(item(id)));
        }
        return parts;
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(new ResourceLocation(id));
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        ModDataComponents.set(stack, ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static com.kuronami.ricetomeetyou.serving.VesselBlockEntity vessel(GameTestHelper helper) {
        return ForgeTestSupport.blockEntity(helper, VESSEL);
    }

    private static void place(GameTestHelper helper, ItemStack stack, ServerPlayer player) {
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(VESSEL), stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit) == InteractionResult.SUCCESS,
                "the bowl refused " + BowlAssembly.idOf(stack));
    }

    private static void eat(GameTestHelper helper, ServerPlayer player) {
        check(helper, ForgeTestSupport.noItemUse(helper.getBlockState(VESSEL), helper.getLevel(), player, hit(helper))
                == InteractionResult.SUCCESS, "the bowl refused to serve the dish");
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(VESSEL);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
