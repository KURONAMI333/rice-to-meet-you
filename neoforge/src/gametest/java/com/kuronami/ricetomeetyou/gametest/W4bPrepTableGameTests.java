package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class W4bPrepTableGameTests {

    private static final BlockPos LOCAL = new BlockPos(1, 1, 1);
    private static final String MOD = "rice_to_meet_you";

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableRecipesLoadFromTheRegistry(GameTestHelper helper) {
        for (String path : List.of("chuka_men_thick", "chuka_men_medium", "chuka_men_thin",
                "katsuobushi", "raw_dango", "tempura_batter")) {
            var found = helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path));
            check(helper, found.isPresent(), "prep table recipe is missing: " + path);
            PrepTableRecipe recipe = (PrepTableRecipe) found.get().value();
            check(helper, recipe.result().getItem() != Items.AIR, "prep table recipe has no result: " + path);
        }
        PrepTableRecipe thick = prep(helper, "chuka_men_thick");
        PrepTableRecipe medium = prep(helper, "chuka_men_medium");
        PrepTableRecipe thin = prep(helper, "chuka_men_thin");
        check(helper, thick.strokes() == 1 && medium.strokes() == 2 && thin.strokes() == 3,
                "chuka men stroke counts are wrong");
        check(helper, thick.needsTool() && thick.tool().toString().equals(MOD + ":knives"),
                "chuka men does not use the knife tag");
        PrepTableRecipe batter = prep(helper, "tempura_batter");
        check(helper, batter.needsSecond() && !batter.needsTool(),
                "tempura batter must take a second material with a bare hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void noodlesTagHoldsAllThreeWidths(GameTestHelper helper) {
        TagKey<Item> key = TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(MOD, "noodles/chuka"));
        for (Item noodle : List.of(ModItems.CHUKA_MEN_THICK.get(), ModItems.CHUKA_MEN_MEDIUM.get(),
                ModItems.CHUKA_MEN_THIN.get())) {
            check(helper, new ItemStack(noodle).is(key), "noodle is not in the chuka tag: " + noodle);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void knifeStrokesSelectTheNoodleWidth(GameTestHelper helper) {
        face(helper);
        Item[] expected = { ModItems.CHUKA_MEN_THICK.get(), ModItems.CHUKA_MEN_MEDIUM.get(),
                ModItems.CHUKA_MEN_THIN.get(), ModItems.CHUKA_MEN_THIN.get() };
        int[] strokes = { 1, 2, 3, 5 };
        for (int i = 0; i < expected.length; i++) {
            placeFlour(helper);
            for (int n = 0; n < strokes[i]; n++) {
                cutWithKnife(helper);
            }
            PrepTableBlockEntity table = helper.getBlockEntity(LOCAL);
            Integer stored = table.material().get(ModDataComponents.PREP_STROKES);
            check(helper, stored == Math.min(3, strokes[i]),
                    "stroke count on the table is wrong after " + strokes[i] + " cuts");
            ItemStack taken = takeBare(helper, true);
            check(helper, taken.getItem() == expected[i], "wrong noodle width after " + strokes[i] + " cuts");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zeroStrokesGiveTheFlourBack(GameTestHelper helper) {
        face(helper);
        placeFlour(helper);
        ItemStack taken = takeBare(helper, true);
        check(helper, taken.getItem() == ModItems.WHEAT_FLOUR.get(), "uncut flour was not returned");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void strokesTravelInTheUpdateTag(GameTestHelper helper) {
        face(helper);
        placeFlour(helper);
        cutWithKnife(helper);
        cutWithKnife(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(LOCAL);
        CompoundTag tag = table.getUpdateTag(helper.getLevel().registryAccess());
        ItemStack fromTag = ItemStack.parse(helper.getLevel().registryAccess(), tag.getCompound("material"))
                .orElse(ItemStack.EMPTY);
        check(helper, fromTag.getItem() == ModItems.WHEAT_FLOUR.get(), "update tag lost the material");
        check(helper, Integer.valueOf(2).equals(fromTag.get(ModDataComponents.PREP_STROKES)),
                "stroke count is not in the update tag");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void katsuobushiCountFollowsTheBonitoSize(GameTestHelper helper) {
        fish(helper, 4, FishTier.SMALL);
        fish(helper, 6, FishTier.MEDIUM);
        fish(helper, 8, FishTier.LARGE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeBonitoGivesTheSameCount(GameTestHelper helper) {
        ItemStack bonito = new ItemStack(ModItems.RAW_BONITO.get());
        FishSizes.attach(bonito, new FishSizeData(1.9f, FishTier.LARGE));
        bonito.set(ModDataComponents.IKEJIME, true);
        place(helper, bonito);
        cutWithKnife(helper);
        ItemStack taken = drop(helper, ModItems.KATSUOBUSHI.get());
        check(helper, taken.getCount() == 8, "ikejime bonito gave the wrong katsuobushi count");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dashiAcceptsTheNewKatsuobushi(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.setBlock(new BlockPos(1, 2, 1), ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(new BlockPos(1, 2, 1));
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.DRIED_KELP), false);
        items.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.KATSUOBUSHI.get()), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 40; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.DASHI.get(),
                    "dashi did not simmer with the new katsuobushi");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandRollsRiceFlourIntoRawDango(GameTestHelper helper) {
        face(helper);
        place(helper, new ItemStack(ModItems.RICE_FLOUR.get()));
        takeBare(helper, false);
        ItemStack taken = drop(helper, ModItems.RAW_DANGO.get());
        check(helper, taken.getCount() == 2, "rolling rice flour did not give two raw dango");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsRawDangoIntoDango(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.RAW_DANGO.get()), false);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 20; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.DANGO.get(),
                    "the pot did not boil raw dango");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void flourAndEggMakeTempuraBatterByBareHand(GameTestHelper helper) {
        face(helper);
        place(helper, new ItemStack(ModItems.WHEAT_FLOUR.get()));
        Player withEgg = mockPlayer(helper, new ItemStack(Items.EGG), false);
        BlockState state = helper.getBlockState(LOCAL);
        BlockPos abs = helper.absolutePos(LOCAL);
        check(helper, state.useItemOn(withEgg.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        withEgg, InteractionHand.MAIN_HAND, hitAt(abs, true)) == ItemInteractionResult.SUCCESS,
                "egg was not placed on the second row");
        takeBare(helper, false);
        ItemStack battery = drop(helper, ModItems.TEMPURA_BATTER.get());
        check(helper, !battery.isEmpty(), "bare hand did not mix tempura batter");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void batterWithoutEggLeavesTheFlourAlone(GameTestHelper helper) {
        face(helper);
        place(helper, new ItemStack(ModItems.WHEAT_FLOUR.get()));
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        BlockState state = helper.getBlockState(LOCAL);
        BlockPos abs = helper.absolutePos(LOCAL);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hitAt(abs, false)) == InteractionResult.SUCCESS,
                "bare hand did not take the flour back without the egg");
        PrepTableBlockEntity table = helper.getBlockEntity(LOCAL);
        check(helper, table.material().isEmpty() && table.second().isEmpty()
                        && bare.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.WHEAT_FLOUR.get(),
                "the flour was consumed without an egg");
        check(helper, drop(helper, ModItems.TEMPURA_BATTER.get()).isEmpty(),
                "batter appeared without an egg");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTheTableDropsPartiallyCutFlour(GameTestHelper helper) {
        face(helper);
        placeFlour(helper);
        cutWithKnife(helper);
        cutWithKnife(helper);
        BlockPos abs = helper.absolutePos(LOCAL);
        helper.getLevel().destroyBlock(abs, true);
        ItemStack dropped = drop(helper, ModItems.WHEAT_FLOUR.get());
        check(helper, !dropped.isEmpty(), "partially cut flour was lost when the table broke");
        helper.succeed();
    }

    private static PrepTableRecipe prep(GameTestHelper helper, String path) {
        return (PrepTableRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path))
                .orElseThrow().value();
    }

    private static void fish(GameTestHelper helper, int count, FishTier tier) {
        ItemStack bonito = new ItemStack(ModItems.RAW_BONITO.get());
        for (var entity : new java.util.ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
        FishSizes.attach(bonito, new FishSizeData(1.0f, tier));
        place(helper, bonito);
        cutWithKnife(helper);
        ItemStack taken = drop(helper, ModItems.KATSUOBUSHI.get());
        check(helper, taken.getCount() == count, "wrong katsuobushi count for " + tier.id());
    }

    private static void placeFlour(GameTestHelper helper) {
        place(helper, new ItemStack(ModItems.WHEAT_FLOUR.get()));
    }

    private static void place(GameTestHelper helper, ItemStack stack) {
        face(helper);
        Player player = mockPlayer(helper, stack, false);
        BlockState state = helper.getBlockState(LOCAL);
        BlockPos abs = helper.absolutePos(LOCAL);
        check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        player, InteractionHand.MAIN_HAND, hitAt(abs, false)) == ItemInteractionResult.SUCCESS,
                "material was not placed on the table");
    }

    private static void cutWithKnife(GameTestHelper helper) {
        Player player = mockPlayer(helper, new ItemStack(ModItems.KNIFE.get()), false);
        BlockState state = helper.getBlockState(LOCAL);
        BlockPos abs = helper.absolutePos(LOCAL);
        state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                player, InteractionHand.MAIN_HAND, hitAt(abs, false));
    }

    private static ItemStack takeBare(GameTestHelper helper, boolean sneaking) {
        Player player = mockPlayer(helper, ItemStack.EMPTY, sneaking);
        BlockState state = helper.getBlockState(LOCAL);
        BlockPos abs = helper.absolutePos(LOCAL);
        check(helper, state.useWithoutItem(helper.getLevel(), player, hitAt(abs, false)) == InteractionResult.SUCCESS,
                "bare hand could not take from the table");
        return player.getItemInHand(InteractionHand.MAIN_HAND);
    }

    private static ItemStack drop(GameTestHelper helper, Item item) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == item) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void face(GameTestHelper helper) {
        helper.setBlock(LOCAL, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitAt(BlockPos pos, boolean secondRow) {
        double z = secondRow ? 0.875D : 0.625D;
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
