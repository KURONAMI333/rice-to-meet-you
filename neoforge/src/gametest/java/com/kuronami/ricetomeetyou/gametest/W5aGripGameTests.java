package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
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
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class W5aGripGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void saltOnigiriHasQualityAndBrokenForm(GameTestHelper helper) {
        ItemStack good = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()), new ItemStack(ModItems.SALT.get()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), ModItems.SALT_ONIGIRI.get(), Quality.SUPERB);
        check(helper, !good.isEmpty(), "salt onigiri was not made");
        check(helper, ModDataComponents.getQuality(good) == Quality.SUPERB, "salt onigiri lost its quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripCrumblesOnigiri(GameTestHelper helper) {
        ItemStack poor = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()), new ItemStack(ModItems.SALT.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS),
                ModItems.SALT_ONIGIRI.get(), Quality.POOR);
        check(helper, !poor.isEmpty(), "poor grip did not make a crumbled onigiri");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void salmonOnigiriAcceptsVanillaCookedSalmon(GameTestHelper helper) {
        ItemStack onigiri = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(Items.COOKED_SALMON), List.of(CheckOutcome.GOOD, CheckOutcome.GOOD),
                ModItems.SALMON_ONIGIRI.get(), Quality.FINE);
        check(helper, !onigiri.isEmpty(), "salmon onigiri was not made from vanilla cooked salmon");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void threeDangoWithStrawberryMakesSanshokuDango(GameTestHelper helper) {
        ItemStack dango = grip(helper, new ItemStack(ModItems.DANGO.get(), 3),
                new ItemStack(com.kuronami.ricetomeetyou.world.ModCrops.produce("strawberry").asItem()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), ModItems.SANSHOKU_DANGO.get(), Quality.SUPERB);
        check(helper, !dango.isEmpty(), "three dango with strawberry did not make sanshoku dango");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daifukuQualityIsTheWeakerOfMochiAndGrip(GameTestHelper helper) {
        ItemStack mochi = new ItemStack(ModItems.MOCHI.get());
        mochi.set(ModDataComponents.QUALITY, new QualityData(Quality.FINE));
        ItemStack daifuku = grip(helper, mochi, new ItemStack(ModItems.ADZUKI_PASTE.get()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), ModItems.DAIFUKU.get(), Quality.SUPERB);
        check(helper, !daifuku.isEmpty(), "daifuku was not made");
        check(helper, ModDataComponents.getQuality(daifuku) == Quality.FINE,
                "daifuku did not take the lower mochi quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorMochiMakesBrokenDaifuku(GameTestHelper helper) {
        ItemStack mochi = new ItemStack(ModItems.MOCHI.get());
        mochi.set(ModDataComponents.QUALITY, new QualityData(Quality.POOR));
        ItemStack daifuku = grip(helper, mochi, new ItemStack(ModItems.ADZUKI_PASTE.get()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), ModItems.DAIFUKU.get(), Quality.SUPERB);
        check(helper, !daifuku.isEmpty(), "poor mochi did not make a broken daifuku");
        check(helper, ModDataComponents.getQuality(daifuku) == Quality.POOR,
                "poor mochi did not make a poor daifuku");
        helper.succeed();
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack material, ItemStack second,
                                  List<CheckOutcome> outcomes, Item expected, Quality expectedQuality) {
        BlockPos local = new BlockPos(1, 1, 1);
        helper.setBlock(local, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        BlockPos absolute = helper.absolutePos(local);
        BlockState state = helper.getBlockState(local);
        Player first = mockPlayer(helper, material, false);
        check(helper, state.useItemOn(first.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), first,
                InteractionHand.MAIN_HAND, hitAt(absolute, false)) == ItemInteractionResult.SUCCESS,
                "the material was not placed");
        Player other = mockPlayer(helper, second, false);
        check(helper, state.useItemOn(other.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), other,
                InteractionHand.MAIN_HAND, hitAt(absolute, true)) == ItemInteractionResult.SUCCESS,
                "the second material was not placed");
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hitAt(absolute, true)) == InteractionResult.SUCCESS,
                "grip work did not start");
        PrepTableBlockEntity table = helper.getBlockEntity(local);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(absolute), absolute, outcomes, table);
        check(helper, outcome.result() == WorkResult.COMPLETED, "the grip work was discarded");
        check(helper, outcome.quality() == expectedQuality, "the grip quality was wrong");
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == expected) {
                return drop.getItem();
            }
        }
        return ItemStack.EMPTY;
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
