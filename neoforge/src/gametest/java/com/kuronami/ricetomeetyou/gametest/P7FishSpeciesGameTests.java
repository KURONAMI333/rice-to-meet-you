package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.KaisendonNaming;
import com.kuronami.ricetomeetyou.fish.FishSpeciesTags;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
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
 * 魚種タグに入っている他MODの魚を「同じ魚」として握り・効果・海鮮丼の名前に効かせる確認（0.7 P7-1c・1d）。
 *
 * <p>P7-1 の代役（{@code #c:foods/raw_tuna} の魚と {@code #c:foods/raw_fish} だけの魚）を使うので、
 * 他MODの jar が無くても走る。魚種を ID ではなく魚種タグで引けているかを見る。
 */
@GameTestHolder("rice_to_meet_you")
public class P7FishSpeciesGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    /** (a) {@code #c:foods/raw_tuna} の魚の切り身が、こちらのマグロの握りになり同じ効果が付く。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void foreignTunaFromSpeciesTagGripsAsTuna(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.TUNA_FISH.get());
        String fishId = idOf(fish);
        FishSpeciesTags.Species species = FishSpeciesTags.of(fish);
        verify(helper, species != null && species.tag().equals(FishTags.RAW_TUNA),
                "the stand-in tuna is not in our tuna species tag: item=" + fishId);

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fish);
        verify(helper, !fillets.isEmpty(), "cutting the stand-in tuna dropped no fillet: item=" + fishId);
        ItemStack akami = firstOf(fillets, ModItems.TUNA_AKAMI_FILLET.get());
        ItemStack fillet = akami.isEmpty() ? fillets.get(0) : akami;
        verify(helper, ingredientsOf(fillet).size() == 1 && ingredientsOf(fillet).get(0).id().equals(fishId),
                "the stand-in tuna fillet lost the fish as its ingredient: " + ingredientsOf(fillet));
        boolean toro = fillet.is(ModItems.TUNA_TORO_FILLET.get());
        String neta = toro ? "rice_to_meet_you:tuna_toro" : "rice_to_meet_you:tuna_akami";
        verify(helper, SashimiRules.sourceFor(fillet).equals(neta),
                "the stand-in tuna fillet became " + SashimiRules.sourceFor(fillet) + " instead of " + neta);
        verify(helper, NigiriRecipes.accepts(fillet),
                "the stand-in tuna fillet from the species tag cannot be gripped: item=" + fishId);

        clearDrops(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
        table.setSecond(fillet.copy());
        finish(helper, PrepTableBlock.GRIP_RECIPE, HandWorkType.GRIP, List.of(CheckOutcome.GOOD));

        String nigiriId = toro ? "rice_to_meet_you:tuna_toro_nigiri" : "rice_to_meet_you:tuna_akami_nigiri";
        Item expected = BuiltInRegistries.ITEM.get(ResourceLocation.parse(nigiriId));
        ItemStack nigiri = drop(helper, expected);
        verify(helper, !nigiri.isEmpty() && idOf(nigiri).equals(nigiriId),
                "the stand-in tuna fillet did not become " + nigiriId + ": drops=" + dropIds(helper));

        FixedDish ours = toro ? DishCatalog.TUNA_TORO_NIGIRI : DishCatalog.TUNA_AKAMI_NIGIRI;
        List<String> effects = DishEffects.effectsFor(nigiri).stream().map(EffectApplication::effectId).toList();
        verify(helper, effects.equals(ours.effects()),
                "the stand-in tuna nigiri got different effects from our " + nigiriId + ": " + effects);
        helper.succeed();
    }

    /** (b) 魚種タグの魚から作った刺身を載せた海鮮丼が、こちらのマグロと同じ「鉄火」になる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void foreignTunaSashimiNamesTheKaisendonTekka(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.TUNA_FISH.get());
        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fish);
        verify(helper, !fillets.isEmpty(), "cutting the stand-in tuna dropped no fillet: item=" + idOf(fish));
        ItemStack fillet = fillets.get(0);
        String neta = SashimiRules.sourceFor(fillet);
        verify(helper, neta.equals("rice_to_meet_you:tuna_akami") || neta.equals("rice_to_meet_you:tuna_toro"),
                "the stand-in tuna fillet took the wrong neta: " + neta);

        clearDrops(helper);
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the stand-in tuna fillet dropped no sashimi piece");
        verify(helper, ingredientsOf(piece).size() == 1 && ingredientsOf(piece).get(0).id().equals(neta),
                "the sashimi lost the tuna neta: " + ingredientsOf(piece));

        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.SUSHI_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.5F, 0.5F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "the donburi did not assemble one kaisendon");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "the donburi did not make kaisendon");

        List<String> ids = ingredientsOf(dish).stream().map(Ingredient::id).toList();
        verify(helper, KaisendonNaming.nameKey(ids).endsWith(".tekka"),
                "the stand-in tuna kaisendon was not named tekka: ids=" + ids
                        + " key=" + KaisendonNaming.nameKey(ids));
        verify(helper, dish.getDisplayName().getString().contains("Tekka"),
                "the tekka name was not applied: " + dish.getDisplayName().getString());

        String effect = neta.equals("rice_to_meet_you:tuna_toro")
                ? "rice_to_meet_you:marbled"
                : "rice_to_meet_you:migration";
        List<String> effects = DishEffects.effectsFor(dish).stream().map(EffectApplication::effectId).toList();
        verify(helper, effects.equals(List.of(effect)),
                "the stand-in tuna kaisendon got the wrong effect: " + effects);
        helper.succeed();
    }

    /** (c) どの魚種タグにも入っていない魚は、ID に tuna を含んでも握れず効果も付かず、海鮮丼は汎用名のまま。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownTunaOutsideSpeciesTagsStaysGeneric(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.UNKNOWN_TUNA.get());
        String fishId = idOf(fish);
        verify(helper, fish.is(FishTags.COMMON_RAW_FISH),
                "the stand-in fish is not in #c:foods/raw_fish: item=" + fishId);
        verify(helper, fishId.contains("tuna"), "the stand-in fish lost tuna from its ID: item=" + fishId);
        verify(helper, FishSpeciesTags.of(fish) == null,
                "the fish in no species tag was treated as a species: item=" + fishId);
        String alone = KaisendonNaming.nameKey(List.of(fishId));
        verify(helper, alone.endsWith(".many"),
                "the ID alone named the kaisendon tekka: key=" + alone);

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fish);
        verify(helper, !fillets.isEmpty(), "cutting the stand-in fish dropped no fillet: item=" + fishId);
        ItemStack fillet = fillets.get(0);
        verify(helper, ingredientsOf(fillet).size() == 1 && ingredientsOf(fillet).get(0).id().equals(fishId),
                "the unknown fish fillet lost the fish as its ingredient: " + ingredientsOf(fillet));
        verify(helper, SashimiRules.sourceFor(fillet).equals(fishId),
                "the unknown fish fillet took a species neta: " + SashimiRules.sourceFor(fillet));
        verify(helper, !NigiriRecipes.accepts(fillet),
                "the fish in no species tag could be gripped into nigiri: item=" + fishId);

        clearDrops(helper);
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the unknown fish fillet dropped no sashimi piece");
        verify(helper, ingredientsOf(piece).size() == 1 && ingredientsOf(piece).get(0).id().equals(fishId),
                "the unknown fish sashimi lost the fish: " + ingredientsOf(piece));

        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
        table.setSecond(fillet.copy());
        verify(helper, !table.hasRiceAndFillet(),
                "the fish in no species tag was accepted by the prep table as nigiri: item=" + fishId);

        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.SUSHI_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.5F, 0.5F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "the donburi did not assemble one kaisendon");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "the donburi did not make kaisendon");
        List<String> ids = ingredientsOf(dish).stream().map(Ingredient::id).toList();
        verify(helper, KaisendonNaming.nameKey(ids).endsWith(".many"),
                "the fish in no species tag named the kaisendon " + KaisendonNaming.nameKey(ids)
                        + " instead of the generic name: ids=" + ids);
        verify(helper, !dish.getDisplayName().getString().contains("Tekka"),
                "the fish in no species tag was named tekka: " + dish.getDisplayName().getString());
        verify(helper, DishEffects.effectsFor(dish).isEmpty(),
                "the fish in no species tag gave the kaisendon an effect: " + DishEffects.effectsFor(dish));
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
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == ModItems.SASHIMI_PIECE.get()) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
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

    private static void finish(GameTestHelper helper, ResourceLocation recipe,
                               HandWorkType work, List<CheckOutcome> outcomes) {
        clearDrops(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        var worker = java.util.UUID.randomUUID();
        WorkRecordManager.start(worker, abs, recipe, table.currentMaterials(), work);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs, outcomes, table);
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
        verify(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS, "material was not placed");
    }

    private static List<Ingredient> ingredientsOf(ItemStack stack) {
        return ModDataComponents.getIngredients(stack);
    }

    private static ItemStack firstOf(List<ItemStack> stacks, Item item) {
        for (ItemStack stack : stacks) {
            if (stack.getItem() == item) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack drop(GameTestHelper helper, Item expected) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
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
