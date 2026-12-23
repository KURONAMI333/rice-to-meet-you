package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.dish.KaisendonNaming;
import com.kuronami.ricetomeetyou.fish.FishSpeciesTags;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.7 の独立レビューの指摘のうち、他MODの魚の扱いを直したことの確認（P7-I）。
 *
 * <p>(1) 具が他MODマグロの ID のまま残った刺身でも、海鮮丼の名前と効果が食い違わない。
 * (2) 魚種タグに入っているだけで捌き方を持たない魚は、握れず効果も付かない知らない魚のまま。
 * (3) ID が {@code salmon} で終わるだけの他MODの魚は鮭と名乗らず、バニラの鮭は今まで通り鮭。
 */
@GameTestHolder("rice_to_meet_you")
public class P7iReviewGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    private static final String TUNA_AKAMI = "rice_to_meet_you:tuna_akami";
    private static final String MIGRATION = "rice_to_meet_you:migration";

    /** (1) 具の ID が他MODマグロのままの刺身を載せた海鮮丼が、鉄火の名前とマグロの効果を両方持つ。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void foreignTunaPieceKeepsNameAndEffectTogether(GameTestHelper helper) {
        String fishId = idOf(new ItemStack(GametestItems.TUNA_FISH.get()));
        verify(helper, FishSpeciesTags.isTuna(fishId),
                "the stand-in tuna is not in our tuna species tag: item=" + fishId);

        // 直す前のデータ: 具が他MODの魚の ID のまま残った刺身。
        ItemStack piece = pieceOf(fishId);
        ItemStack dish = kaisendonOf(helper, piece);
        List<String> ids = ingredientIdsOf(dish);
        verify(helper, ids.equals(List.of(TUNA_AKAMI)),
                "the foreign tuna piece was not read as our tuna neta: ids=" + ids);
        verify(helper, KaisendonNaming.nameKey(ids).endsWith(".tekka"),
                "the foreign tuna kaisendon was not named tekka: ids=" + ids);
        List<String> effects = effectIds(dish);
        verify(helper, effects.equals(List.of(MIGRATION)),
                "the foreign tuna kaisendon got the tekka name without the tuna effect: " + effects);
        helper.succeed();
    }

    /** (2) 魚種タグに入っているだけで捌き方を持たない魚は、知らない魚として扱われる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void speciesWithoutFilletMethodStaysUnknown(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.BONITO_FISH.get());
        String fishId = idOf(fish);
        FishSpeciesTags.Species species = FishSpeciesTags.of(fish);
        verify(helper, species != null && species.tag().equals(FishTags.RAW_BONITO),
                "the stand-in bonito is not in our bonito species tag: item=" + fishId);

        setUpRun(helper);
        clearDrops(helper);
        ItemStack fillet = cutFish(helper, fish);
        verify(helper, !fillet.isEmpty(),
                "cutting the stand-in bonito dropped no fillet: item=" + fishId + " drops=" + dropIds(helper));
        verify(helper, ingredientIdsOf(fillet).equals(List.of(fishId)),
                "the stand-in bonito fillet lost the fish as its ingredient: " + ingredientIdsOf(fillet));
        verify(helper, SashimiRules.sourceFor(fillet).equals(fishId),
                "the species tag alone gave the bonito fillet the tuna neta: "
                        + SashimiRules.sourceFor(fillet));
        verify(helper, !NigiriRecipes.accepts(fillet),
                "the fish in a species tag without a fillet method could be gripped: item=" + fishId);

        clearDrops(helper);
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the stand-in bonito fillet dropped no sashimi piece");
        verify(helper, ingredientIdsOf(piece).equals(List.of(fishId)),
                "the stand-in bonito sashimi lost the fish: " + ingredientIdsOf(piece));

        ItemStack dish = kaisendonOf(helper, piece);
        List<String> ids = ingredientIdsOf(dish);
        verify(helper, KaisendonNaming.nameKey(ids).endsWith(".many"),
                "the stand-in bonito named the kaisendon " + KaisendonNaming.nameKey(ids)
                        + " instead of the generic name: ids=" + ids);
        List<String> effects = effectIds(dish);
        verify(helper, effects.isEmpty(),
                "the fish in a species tag without a fillet method gave an effect: " + effects);
        helper.succeed();
    }

    /** (2) 未知魚から直接出る刺身片にも、捌きの出来が品質として付く（GREAT は特上、MISS は並以下）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void directSashimiQualityFollowsWorkOutcome(GameTestHelper helper) {
        setUpRun(helper);
        clearDrops(helper);
        ItemStack greatPiece = cutFish(helper, new ItemStack(GametestItems.BONITO_FISH.get()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT));
        verify(helper, greatPiece.getItem() == ModItems.SASHIMI_PIECE.get(),
                "the unknown fish did not become a direct sashimi piece");
        verify(helper, ModDataComponents.getQuality(greatPiece) == Quality.SUPERB,
                "a GREAT cut of the unknown fish did not produce a SUPERB piece: "
                        + ModDataComponents.getQuality(greatPiece));
        verify(helper, !LiveFish.hasIkejime(greatPiece),
                "a direct sashimi piece was marked as a live-fish fillet");

        clearDrops(helper);
        ItemStack missPiece = cutFishWithPlacedKnife(helper, new ItemStack(GametestItems.BONITO_FISH.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS));
        verify(helper, missPiece.getItem() == ModItems.SASHIMI_PIECE.get(),
                "the unknown fish did not become a direct sashimi piece on a MISS cut");
        verify(helper, ModDataComponents.getQuality(missPiece) == Quality.POOR,
                "a MISS cut of the unknown fish did not produce a POOR piece: "
                        + ModDataComponents.getQuality(missPiece));
        helper.succeed();
    }

    /** (3) ID が salmon で終わるだけの他MODの魚は鮭と名乗らず、汎用名のまま。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void salmonSuffixAloneDoesNotNameTheKaisendonSalmon(GameTestHelper helper) {
        String foreignId = idOf(new ItemStack(GametestItems.SALMON.get()));
        verify(helper, foreignId.endsWith(":salmon") && !foreignId.equals("minecraft:salmon"),
                "the stand-in fish is not an unknown fish whose ID ends with salmon: item=" + foreignId);

        String foreign = kaisendonNameForFish(helper, new ItemStack(GametestItems.SALMON.get()));
        verify(helper, foreign.endsWith(".many"),
                "the ID alone named the kaisendon salmon: item=" + foreignId + " key=" + foreign);
        helper.succeed();
    }

    /** (3) バニラの鮭は今まで通り「鮭」の海鮮丼になる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaSalmonKeepsTheKaisendonSalmonName(GameTestHelper helper) {
        String vanilla = kaisendonNameForFish(helper, new ItemStack(Items.SALMON));
        verify(helper, vanilla.endsWith(".salmon"),
                "the vanilla salmon kaisendon was not named salmon: key=" + vanilla);
        helper.succeed();
    }

    /** 魚を捌いて刺身にし、ご飯と一緒に丼へ載せて、海鮮丼の名前のキーを返す。 */
    private static String kaisendonNameForFish(GameTestHelper helper, ItemStack fish) {
        setUpRun(helper);
        clearDrops(helper);
        ItemStack fillet = cutFish(helper, fish);
        verify(helper, !fillet.isEmpty(),
                "cutting " + idOf(fish) + " dropped no fillet: drops=" + dropIds(helper));
        clearDrops(helper);
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the fillet of " + idOf(fish) + " dropped no sashimi piece");
        return KaisendonNaming.nameKey(ingredientIdsOf(kaisendonOf(helper, piece)));
    }

    /** 具の ID だけを持つ刺身。直す前のデータを再現する。 */
    private static ItemStack pieceOf(String ingredientId) {
        ItemStack piece = new ItemStack(ModItems.SASHIMI_PIECE.get());
        piece.set(ModDataComponents.INGREDIENTS,
                new IngredientListData(List.of(new Ingredient(ingredientId))));
        return piece;
    }

    /** ご飯と刺身を丼に載せ、組み上がった海鮮丼を返す。 */
    private static ItemStack kaisendonOf(GameTestHelper helper, ItemStack piece) {
        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.COOKED_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.5F, 0.5F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "the donburi did not assemble one dish");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "the donburi did not make kaisendon");
        return dish;
    }

    /** 魚を包丁で捌き、落ちた切り身（未知魚は直接の刺身片）を1枚返す。 */
    private static ItemStack cutFish(GameTestHelper helper, ItemStack fish) {
        return cutFish(helper, fish, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT));
    }

    private static ItemStack cutFish(GameTestHelper helper, ItemStack fish, List<CheckOutcome> outcomes) {
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, new ItemStack(ModItems.KNIFE.get()), 0.125D, 1.0D);
        return cutFishWithPlacedKnife(helper, fish, outcomes);
    }

    /** 包丁を置いたままの調理台へ魚だけ置いて捌く。2回目の捌きで使う。 */
    private static ItemStack cutFishWithPlacedKnife(GameTestHelper helper, ItemStack fish, List<CheckOutcome> outcomes) {
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, fish.copy(), 0.625D, 0.5D);
        completeCut(helper, abs, outcomes);
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().is(PrepTags.FILLETS) || entity.getItem().getItem() == ModItems.SASHIMI_PIECE.get()) {
                return entity.getItem().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    /** 切り身を包丁で切って刺身を返す（既に刺身片ならそのまま返す）。 */
    private static ItemStack cutFillet(GameTestHelper helper, ItemStack fillet) {
        if (fillet.getItem() == ModItems.SASHIMI_PIECE.get()) {
            return fillet;
        }
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, fillet.copy(), 0.625D, 0.5D);
        completeCut(helper, abs);
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == ModItems.SASHIMI_PIECE.get()) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void completeCut(GameTestHelper helper, BlockPos abs) {
        completeCut(helper, abs, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT));
    }

    private static void completeCut(GameTestHelper helper, BlockPos abs, List<CheckOutcome> outcomes) {
        BlockState state = helper.getBlockState(TABLE);
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare,
                hit(abs, 0.625D)) == InteractionResult.SUCCESS, "cut work did not start");
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                outcomes, table);
        verify(helper, outcome.result() == WorkResult.COMPLETED, "cut work was discarded");
    }

    private static void setUpRun(GameTestHelper helper) {
        // サイズ情報を持たない他MODの魚は中くらいの魚として扱われ、調理台3台分の長さが要る。
        for (BlockPos pos : TABLE_RUN) {
            helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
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
        verify(helper, result == ItemInteractionResult.SUCCESS,
                "an ingredient was not placed on the vessel: result=" + result + " item=" + stack);
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, ItemStack stack,
                              double z, double y) {
        Player player = mockPlayer(helper, stack, true);
        ItemInteractionResult result = state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false));
        verify(helper, result == ItemInteractionResult.SUCCESS,
                "material was not placed: item=" + idOf(stack) + " result=" + result);
    }

    private static List<String> ingredientIdsOf(ItemStack stack) {
        return ModDataComponents.getIngredients(stack).stream().map(Ingredient::id).toList();
    }

    private static List<String> effectIds(ItemStack dish) {
        return DishEffects.effectsFor(dish).stream().map(EffectApplication::effectId).toList();
    }

    private static List<String> dropIds(GameTestHelper helper) {
        List<String> ids = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            ids.add(idOf(entity.getItem()));
        }
        return ids;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static String idOf(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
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
