package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 他MODの魚を実物で受ける確認。Aquaculture 2 の {@code aquaculture:atlantic_cod} を例にする。
 *
 * <p>この GameTest は他のMODの jar を {@code neoforge/versions/1.21.1/run-gametest/mods/} に置いた時だけ実物を検査し、
 * 無い時はログを出して通す（ビルドに外部 jar の依存を足さない）。魚は {@code #c:foods/raw_fish} 経由で
 * 刺身・海鮮丼の受け口タグに入り、切り身を経ても具の ID は元の魚のままなので効果は付かない、を確かめる。
 */
@GameTestHolder("rice_to_meet_you")
public class W11aForeignFishGameTests {

    private static final Logger LOGGER = LoggerFactory.getLogger("rice_to_meet_you/w11a");
    private static final ResourceLocation AQUACULTURE_COD = ResourceLocation.parse("aquaculture:atlantic_cod");

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void foreignFishIsOnlyAnIngredientWithNoEffect(GameTestHelper helper) {
        if (!BuiltInRegistries.ITEM.containsKey(AQUACULTURE_COD)) {
            LOGGER.info("[W11a] aquaculture:atlantic_cod is not loaded, skipping the foreign fish checks");
            helper.succeed();
            return;
        }
        Item fish = BuiltInRegistries.ITEM.get(AQUACULTURE_COD);
        String fishId = AQUACULTURE_COD.toString();
        ItemStack fishStack = new ItemStack(fish);
        verify(helper, fishStack.is(FishTags.COMMON_RAW_FISH),
                "foreign fish did not enter the common raw fish tag: item=" + fishId
                        + " tag=" + FishTags.COMMON_RAW_FISH.location());
        verify(helper, !fishStack.is(FishTags.RAW_TUNA),
                "foreign fish entered our tuna species tag: item=" + fishId
                        + " tag=" + FishTags.RAW_TUNA.location());

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fishStack);
        verify(helper, !fillets.isEmpty(), "cutting the foreign fish dropped no fillet: " + fishId);
        for (ItemStack fillet : fillets) {
            List<Ingredient> ingredients = ModDataComponents.getIngredients(fillet);
            verify(helper, ingredients.size() == 1 && ingredients.get(0).id().equals(fishId),
                    "fillet lost the foreign fish as its ingredient: item="
                            + BuiltInRegistries.ITEM.getKey(fillet.getItem()) + " ingredients=" + ingredients);
        }

        ItemStack piece = cutFillet(helper, fillets.get(0));
        verify(helper, !piece.isEmpty(), "cutting the fillet dropped no sashimi piece");
        verify(helper, ModDataComponents.getIngredients(piece).size() == 1
                        && ModDataComponents.getIngredients(piece).get(0).id().equals(fishId),
                "sashimi lost the foreign fish as its ingredient: "
                        + ModDataComponents.getIngredients(piece));

        verify(helper, assembleSashimi(helper, piece, fishId), "the foreign fish was not accepted as sashimi");
        verify(helper, assembleKaisendon(helper, piece, fishId), "the foreign fish was not accepted as kaisendon");

        LOGGER.info("[W11a] aquaculture:atlantic_cod passed the sashimi/kaisendon checks with no effect");
        helper.succeed();
    }

    /**
     * Aquaculture が無くても走る同じ確認。{@code #c:foods/raw_fish} に入れた試験用の魚を、切り身→刺身まで通し、
     * 刺身の具が切り身の種類（マグロ）でなく元の魚のままか、衣のエビ（海老天の材料）に入らないかを見る。
     * 2026-11-23 R1 C で、刺身が切り身の種類を先に返してマグロの効果が付くのと、エビの受け口が生魚全般を含むのを見つけた。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownFishSashimiKeepsTheFishAndIsNotShrimp(GameTestHelper helper) {
        ItemStack fishStack = new ItemStack(GametestItems.UNKNOWN_FISH.get());
        String fishId = BuiltInRegistries.ITEM.getKey(fishStack.getItem()).toString();
        verify(helper, fishStack.is(FishTags.COMMON_RAW_FISH),
                "test fish is not in the common raw fish tag");
        verify(helper, !fishStack.is(FishTags.RAW_TUNA),
                "test fish entered our tuna species tag");
        verify(helper, !fishStack.is(FishTags.RAW_SHRIMP), "any raw fish was accepted as shrimp (battered_shrimp)");
        verify(helper, !new ItemStack(net.minecraft.world.item.Items.COD).is(FishTags.RAW_SHRIMP),
                "cod was accepted as shrimp (battered_shrimp)");
        verify(helper, new ItemStack(ModItems.RAW_SHRIMP.get()).is(FishTags.RAW_SHRIMP),
                "raw shrimp left the shrimp tag");

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fishStack);
        verify(helper, !fillets.isEmpty(), "cutting the test fish dropped no fillet");
        ItemStack fillet = fillets.get(0);
        verify(helper, com.kuronami.ricetomeetyou.prep.SashimiRules.sourceFor(fillet).equals(fishId),
                "sashimi source of a foreign fish fillet was "
                        + com.kuronami.ricetomeetyou.prep.SashimiRules.sourceFor(fillet));
        helper.getEntities(EntityType.ITEM).forEach(e -> e.discard());
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the fillet dropped no sashimi piece");
        List<Ingredient> ingredients = ModDataComponents.getIngredients(piece);
        verify(helper, ingredients.size() == 1 && ingredients.get(0).id().equals(fishId),
                "sashimi took the fillet kind instead of the fish: " + ingredients);

        // マグロの切り身（元の魚の記録がこの MOD の魚）は今まで通りマグロの具になる。
        ItemStack tuna = new ItemStack(ModItems.TUNA_AKAMI_FILLET.get());
        verify(helper, com.kuronami.ricetomeetyou.prep.SashimiRules.sourceFor(tuna)
                        .equals("rice_to_meet_you:tuna_akami"),
                "tuna fillet lost its neta: " + com.kuronami.ricetomeetyou.prep.SashimiRules.sourceFor(tuna));
        helper.succeed();
    }

    private static List<ItemStack> cutFish(GameTestHelper helper, ItemStack fish) {
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, new ItemStack(ModItems.KNIFE.get()), 0.125D, 1.0D);
        place(helper, state, abs, fish.copy(), 0.625D, 0.5D);
        completeCut(helper, abs);
        List<ItemStack> fillets = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            ItemStack stack = entity.getItem();
            if (stack.is(ModItems.TUNA_AKAMI_FILLET.get()) || stack.is(ModItems.TUNA_TORO_FILLET.get())) {
                fillets.add(stack.copy());
            }
        }
        return fillets;
    }

    private static ItemStack cutFillet(GameTestHelper helper, ItemStack fillet) {
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, fillet.copy(), 0.625D, 0.5D);
        completeCut(helper, abs);
        return findDropped(helper, ModItems.SASHIMI_PIECE.get());
    }

    private static void completeCut(GameTestHelper helper, BlockPos abs) {
        BlockState state = helper.getBlockState(TABLE);
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare,
                hit(abs, 0.625D)) == InteractionResult.SUCCESS, "cut work did not start");
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), table);
        verify(helper, outcome.result() == WorkResult.COMPLETED, "cut work was discarded");
    }

    private static boolean assembleSashimi(GameTestHelper helper, ItemStack piece, String fishId) {
        freshVessel(helper, ModBlocks.PLATE.get().defaultBlockState());
        placeOnVessel(helper, piece.copy(), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.8F, 0.8F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        if (vessel.contents().count() != 1) {
            helper.fail("plate did not assemble one sashimi dish");
        }
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.SASHIMI.get(), "plate did not make sashimi");
        verify(helper, ModDataComponents.getIngredients(dish).size() == 2,
                "sashimi lost its ingredient list");
        verify(helper, ModDataComponents.getIngredients(dish).stream().allMatch(i -> i.id().equals(fishId)),
                "sashimi ingredient was not the foreign fish: " + ModDataComponents.getIngredients(dish));
        verify(helper, DishEffects.effectsFor(dish).isEmpty(),
                "foreign fish gave the sashimi an effect: " + DishEffects.effectsFor(dish));
        return true;
    }

    private static boolean assembleKaisendon(GameTestHelper helper, ItemStack piece, String fishId) {
        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.SUSHI_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.5F, 0.5F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        if (vessel.contents().count() != 1) {
            helper.fail("donburi did not assemble one kaisendon");
        }
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "donburi did not make kaisendon");
        verify(helper, ModDataComponents.getIngredients(dish).stream().anyMatch(i -> i.id().equals(fishId)),
                "kaisendon ingredient was not the foreign fish: " + ModDataComponents.getIngredients(dish));
        verify(helper, DishEffects.effectsFor(dish).isEmpty(),
                "foreign fish gave the kaisendon an effect: " + DishEffects.effectsFor(dish));
        String name = dish.getDisplayName().getString();
        verify(helper, !name.contains("rice_to_meet_you"),
                "kaisendon with one foreign fish showed a raw translation key: " + name);
        return true;
    }

    private static ItemStack findDropped(GameTestHelper helper, Item expected) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void freshVessel(GameTestHelper helper, BlockState state) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, state);
    }

    private static void placeOnVessel(GameTestHelper helper, ItemStack stack, float u, float v) {
        BlockState state = helper.getBlockState(VESSEL);
        BlockPos abs = helper.absolutePos(VESSEL);
        Player player = mockPlayer(helper, stack, false);
        ItemInteractionResult result = state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hit(abs, u, v));
        verify(helper, result == ItemInteractionResult.SUCCESS, "an ingredient was not placed on the vessel: result="
                + result + " item=" + stack + " uv=" + u + "," + v + " state=" + state);
    }

    private static void setUpRun(GameTestHelper helper) {
        // サイズ情報を持たない他MODの魚は中くらいの魚として扱われ、調理台3台分の長さが要る。
        for (BlockPos pos : TABLE_RUN) {
            helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, ItemStack stack,
                              double z, double y) {
        Player player = mockPlayer(helper, stack, true);
        verify(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS, "material was not placed");
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hit(BlockPos pos, double z) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static BlockHitResult hit(BlockPos pos, float u, float v) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) u, pos.getY() + 1.0D, pos.getZ() + (double) v),
                Direction.UP, pos, false);
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
