package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** P2-7d: ちらしは載せた具の効果を全部付け、0.2 の魚の具も刺身・海鮮丼・ちらしで効く。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7dChirashiGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chirashiWithTwoToppingsGivesBothEffectsSplitByCount(GameTestHelper helper) {
        String bream = sourceOfCutPiece(helper, ModItems.SEA_BREAM_FILLET.get());
        String salmon = sourceOfCutPiece(helper, ModItems.SALMON_FILLET.get());
        check(helper, bream.equals("rice_to_meet_you:sea_bream"), "sea bream piece had the wrong source: " + bream);
        check(helper, salmon.equals("minecraft:salmon"), "salmon piece had the wrong source: " + salmon);

        ItemStack toppings = new ItemStack(ModItems.SASHIMI_PIECE.get());
        toppings.set(ModDataComponents.INGREDIENTS, new IngredientListData(
                List.of(new Ingredient(bream), new Ingredient(salmon))));
        toppings.set(ModDataComponents.QUALITY, new QualityData(Quality.REGULAR));

        ItemStack chirashi = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()), toppings,
                ModItems.CHIRASHI.get());
        check(helper, ModDataComponents.getIngredients(chirashi).size() == 2,
                "chirashi did not carry both toppings");

        Quality quality = ModDataComponents.getQuality(chirashi);
        int expected = Math.max(20, EffectDurations.forQuality(quality) / 2);
        ServerPlayer eater = serveAndEat(helper, chirashi, ModBlocks.DONBURI.get());
        MobEffectInstance medetai = eater.getEffect(effect(helper, "rice_to_meet_you:medetai"));
        MobEffectInstance upstream = eater.getEffect(effect(helper, "rice_to_meet_you:upstream"));
        check(helper, medetai != null && upstream != null, "chirashi did not give both topping effects");
        check(helper, medetai.getDuration() == expected, "medetai lasted " + medetai.getDuration()
                + " instead of the half duration " + expected);
        check(helper, upstream.getDuration() == expected, "upstream lasted " + upstream.getDuration()
                + " instead of the half duration " + expected);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void seaBreamSashimiPieceGivesMedetai(GameTestHelper helper) {
        ItemStack piece = cutPiece(helper, ModItems.SEA_BREAM_FILLET.get());
        check(helper, SashimiRules.sourceFor(piece).equals("rice_to_meet_you:sea_bream"),
                "the sea bream piece did not carry the sea bream source");
        ServerPlayer eater = serveAndEat(helper, piece, ModBlocks.PLATE.get());
        MobEffectInstance medetai = eater.getEffect(effect(helper, "rice_to_meet_you:medetai"));
        check(helper, medetai != null, "sea bream sashimi did not give medetai");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chirashiWithOnlyEffectlessToppingGivesNoEffect(GameTestHelper helper) {
        ItemStack piece = cutPiece(helper, ModItems.MACKEREL_FILLET.get());
        ItemStack chirashi = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()), piece,
                ModItems.CHIRASHI.get(), List.of(CheckOutcome.GOOD));
        check(helper, ModDataComponents.getIngredients(chirashi).size() == 1,
                "chirashi lost its effectless topping");
        ServerPlayer eater = serveAndEat(helper, chirashi, ModBlocks.DONBURI.get());
        check(helper, eater.getActiveEffects().isEmpty(), "an effectless chirashi gave an effect");
        helper.succeed();
    }

    private static String sourceOfCutPiece(GameTestHelper helper, Item fillet) {
        return SashimiRules.sourceFor(cutPiece(helper, fillet));
    }

    private static ItemStack cutPiece(GameTestHelper helper, Item fillet) {
        face(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.125D, new ItemStack(ModItems.KNIFE.get()));
        place(helper, state, abs, 0.625D, new ItemStack(fillet));
        Player cook = player(helper);
        check(helper, state.useWithoutItem(helper.getLevel(), cook, hit(abs, 0.625D))
                == InteractionResult.SUCCESS, "the cut work did not start for " + fillet);
        var outcome = WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(TABLE));
        check(helper, outcome.result() == WorkResult.COMPLETED, "the cut work was discarded for " + fillet);
        ItemStack piece = drop(helper, ModItems.SASHIMI_PIECE.get());
        check(helper, !piece.isEmpty(), "cutting " + fillet + " gave no sashimi piece");
        clearDrops(helper);
        return piece.copy();
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack material, ItemStack second, Item expected) {
        return grip(helper, material, second, expected, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT));
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack material, ItemStack second, Item expected,
                                  List<CheckOutcome> outcomes) {
        face(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, material);
        place(helper, state, abs, 0.875D, second);
        Player cook = player(helper);
        check(helper, state.useWithoutItem(helper.getLevel(), cook, hit(abs, 0.875D))
                == InteractionResult.SUCCESS, "the grip work did not start for " + expected);
        var outcome = WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                outcomes, helper.getBlockEntity(TABLE));
        check(helper, outcome.result() == WorkResult.COMPLETED, "the grip work was discarded for " + expected);
        ItemStack result = drop(helper, expected);
        check(helper, !result.isEmpty(), "the grip did not make " + expected);
        clearDrops(helper);
        return result.copy();
    }

    private static ServerPlayer serveAndEat(GameTestHelper helper, ItemStack dish,
                                            net.minecraft.world.level.block.Block vesselBlock) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, vesselBlock.defaultBlockState());
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D,
                abs.getZ() + 0.5D), Direction.UP, abs, false);
        ServerPlayer server = helper.makeMockServerPlayerInLevel();
        server.setItemInHand(InteractionHand.MAIN_HAND, dish.copy());
        check(helper, helper.getBlockState(VESSEL).useItemOn(dish, helper.getLevel(), server,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS, "the vessel refused the dish");
        ServerPlayer eater = helper.makeMockServerPlayerInLevel();
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater, hit)
                == InteractionResult.SUCCESS, "the vessel did not serve the dish");
        check(helper, helper.getBlockState(VESSEL).isAir(), "the vessel was not returned");
        WorkRecordManager.cancel(UUID.fromString("00000000-0000-0000-0000-000000000001"), TABLE);
        return eater;
    }

    private static Holder<MobEffect> effect(GameTestHelper helper, String id) {
        var holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id));
        if (holder.isEmpty()) {
            helper.fail("effect is not registered: " + id);
        }
        return holder.get();
    }

    private static void face(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.AIR.defaultBlockState());
        helper.setBlock(TABLE, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, double z, ItemStack stack) {
        check(helper, state.useItemOn(stack.copy(), helper.getLevel(), sneaking(helper),
                InteractionHand.MAIN_HAND, hit(abs, z)) == ItemInteractionResult.SUCCESS,
                "material was not placed at " + z + ": " + stack);
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(TABLE)));
        return player;
    }

    private static Player sneaking(GameTestHelper helper) {
        Player player = player(helper);
        player.setPose(Pose.CROUCHING);
        return player;
    }

    private static BlockHitResult hit(BlockPos abs, double z) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + z),
                Direction.UP, abs, false);
    }

    private static ItemStack drop(GameTestHelper helper, Item expected) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                return entity.getItem().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new java.util.ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
