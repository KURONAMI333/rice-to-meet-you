package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.Ingredient;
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
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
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
 * 他MODの共通タグ（{@code c:} と {@code farmersdelight:}）の受け口を、代役のアイテム・ブロックで確かめる。
 *
 * <p>代役は gametest の sourceSet の資源で共通タグへ入れる（配布 JAR には入らない）。本物の他MODの jar が
 * 無くても、こちらのタグが共通タグを引けているかを検査できる。
 */
@GameTestHolder("rice_to_meet_you")
public class P7CommonTagGameTests {

    private static final BlockPos DEVICE = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final List<BlockPos> TABLE_RUN = List.of(
            new BlockPos(0, 1, 1), TABLE, new BlockPos(2, 1, 1));
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    /** 他MODの魚種別タグ。こちらのタグが引けているかを、共通タグ側からも見る。 */
    private static final TagKey<Item> COMMON_RAW_TUNA = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "foods/raw_tuna"));

    /** (a) {@code #c:crops/rice} に入った代役の米を、米を使う鍋のレシピが米として受ける。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void commonCropRiceIsAcceptedByARiceRecipe(GameTestHelper helper) {
        ItemStack rice = new ItemStack(GametestItems.CROP_RICE.get());
        verify(helper, rice.is(DeviceTags.RICE),
                "the stand-in rice from #c:crops/rice is not in rice_to_meet_you:rice: item="
                        + BuiltInRegistries.ITEM.getKey(rice.getItem()));

        ItemStack output = boil(helper, rice, Blocks.CAMPFIRE.defaultBlockState(), true);
        verify(helper, output.getItem() == Items.BREAD,
                "the pot did not accept the stand-in rice from #c:crops/rice: output=" + output);
        helper.succeed();
    }

    /** (b) {@code #c:foods/raw_tuna} に入った代役の魚が、こちらのマグロの魚種タグに当たる。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void commonRawTunaMatchesOurTunaSpeciesTag(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.TUNA_FISH.get());
        String fishId = BuiltInRegistries.ITEM.getKey(fish.getItem()).toString();
        verify(helper, fish.is(COMMON_RAW_TUNA),
                "the stand-in fish is not in #c:foods/raw_tuna: item=" + fishId);
        verify(helper, fish.is(FishTags.RAW_TUNA),
                "the stand-in fish from #c:foods/raw_tuna did not reach our tuna species tag: item=" + fishId);
        verify(helper, !fish.is(FishTags.RAW_SHRIMP),
                "the stand-in tuna entered the shrimp tag: item=" + fishId);

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fish);
        verify(helper, !fillets.isEmpty(),
                "the stand-in tuna from #c:foods/raw_tuna produced no tuna fillet: item=" + fishId);
        helper.succeed();
    }

    /**
     * (c) {@code #c:foods/raw_fish} にだけ入る代役の魚が、今までどおり刺身にはなるが、握れず効果も付かない。
     * 魚種タグから広いタグを外した後も未知の魚の受け口が残っていることの確認。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownFishFromCommonTagMakesSashimiButCannotBeGripped(GameTestHelper helper) {
        ItemStack fish = new ItemStack(GametestItems.UNKNOWN_FISH.get());
        String fishId = BuiltInRegistries.ITEM.getKey(fish.getItem()).toString();
        verify(helper, fish.is(FishTags.COMMON_RAW_FISH),
                "the stand-in fish is not in #c:foods/raw_fish: item=" + fishId);
        verify(helper, !fish.is(FishTags.RAW_TUNA),
                "the stand-in fish entered our tuna species tag: item=" + fishId);

        setUpRun(helper);
        List<ItemStack> fillets = cutFish(helper, fish);
        verify(helper, !fillets.isEmpty(),
                "cutting the stand-in fish from #c:foods/raw_fish dropped no fillet: item=" + fishId);
        ItemStack fillet = fillets.get(0);
        verify(helper, SashimiRules.sourceFor(fillet).equals(fishId),
                "the fillet took a species neta instead of the unknown fish: source="
                        + SashimiRules.sourceFor(fillet) + " fish=" + fishId);
        verify(helper, !NigiriRecipes.accepts(fillet),
                "the unknown fish from #c:foods/raw_fish could be gripped into nigiri: item=" + fishId);

        helper.getEntities(EntityType.ITEM).forEach(entity -> entity.discard());
        ItemStack piece = cutFillet(helper, fillet);
        verify(helper, !piece.isEmpty(), "cutting the unknown fish fillet dropped no sashimi piece");
        verify(helper, assembleSashimi(helper, piece, fishId),
                "the unknown fish from #c:foods/raw_fish was not accepted as sashimi");
        helper.succeed();
    }

    /** (d) {@code #farmersdelight:heat_sources} に入った代役のブロックの下で鍋が沸く。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void farmersDelightHeatSourceBoilsThePot(GameTestHelper helper) {
        verify(helper, Blocks.FURNACE.defaultBlockState().is(DeviceTags.HEAT_SOURCES),
                "the stand-in block from #farmersdelight:heat_sources is not our heat source");

        ItemStack rice = new ItemStack(GametestItems.RICE.get());
        ItemStack output = boil(helper, rice, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.LIT, true), false);
        verify(helper, output.getItem() == Items.BREAD,
                "the pot did not boil on a #farmersdelight:heat_sources block: output=" + output);
        helper.succeed();
    }

    /**
     * 鍋1台を用意して材料と水を入れ、熱源の下で1レシピ分回す。
     *
     * @param requireNoHeatWithoutSource 熱源を置く前に沸かないことも見るか（既存の鍋の確認と同じ形）
     */
    private static ItemStack boil(GameTestHelper helper, ItemStack input, BlockState heatSource,
                                  boolean requireNoHeatWithoutSource) {
        helper.setBlock(DEVICE, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(DEVICE);
        BlockPos abs = helper.absolutePos(DEVICE);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, items != null, "no item capability on pot");
        items.insertItem(DeviceBlockEntity.INPUT_A, input.copyWithCount(2), false);

        IFluidHandler fluids = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        verify(helper, fluids != null, "no fluid capability on pot");
        int added = fluids.fill(new FluidStack(Fluids.WATER, DeviceBlockEntity.BUCKET_AMOUNT),
                IFluidHandler.FluidAction.EXECUTE);
        verify(helper, added == DeviceBlockEntity.BUCKET_AMOUNT,
                "the pot did not take a bucket of water: added=" + added);

        // 試験用のレシピは duration 1 なので、早送りの上書きをせず素の tick で回す。
        // 上書きは全試験で共有の静的値で、並行に走る他の試験の進み具合を変えてしまう。
        if (requireNoHeatWithoutSource) {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            verify(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "the pot boiled with no heat source below");
        }
        helper.setBlock(DEVICE.below(), heatSource);
        verify(helper, device.hasHeatSource(), "the heat source below was not detected");
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
        return device.stackInSlot(DeviceBlockEntity.OUTPUT).copy();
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

    private static boolean assembleSashimi(GameTestHelper helper, ItemStack piece, String fishId) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        placeOnVessel(helper, piece.copy(), 0.2F, 0.2F);
        placeOnVessel(helper, piece.copy(), 0.8F, 0.8F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        if (vessel.contents().count() != 1) {
            helper.fail("the plate did not assemble one sashimi dish");
        }
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.SASHIMI.get(), "the plate did not make sashimi");
        List<Ingredient> ingredients = ModDataComponents.getIngredients(dish);
        verify(helper, ingredients.size() == 2 && ingredients.stream().allMatch(i -> i.id().equals(fishId)),
                "the sashimi ingredient was not the unknown fish: " + ingredients);
        verify(helper, DishEffects.effectsFor(dish).isEmpty(),
                "the unknown fish gave the sashimi an effect: " + DishEffects.effectsFor(dish));
        return true;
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
