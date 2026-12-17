package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.eventbus.api.Event;

/**
 * 他MODの机の上に置いた器を、その机への右クリックで操作できること。
 *
 * <p>本物の他MODの机の代わりに、gametest の資源で {@code #rice_to_meet_you:table_surfaces} へ
 * 磨かれた石を足して確かめる（配布 JAR には入らない）。タグの外のブロックには触らないことも見る。
 */
@GameTestHolder("rice_to_meet_you")
@PrefixGameTestTemplate(false)
public class TableSurfaceTagGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);

    @GameTest(template = "empty3x3x3")
    public static void taggedTableForwardsTheHeldDish(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.SMOOTH_STONE);
        check(helper, helper.getBlockState(TABLE).is(TableSurface.TABLE_SURFACES),
                "the stand-in table is not in #rice_to_meet_you:table_surfaces");
        helper.setBlock(TABLE.above(), ModBlocks.SUSHI_GETA.get());

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()));
        PlayerInteractEvent.RightClickBlock event = rightClick(helper, serving, TABLE);
        check(helper, event.isCanceled(), "the tagged table did not take the right click for the vessel above");
        check(helper, event.getCancellationResult() == InteractionResult.SUCCESS,
                "the tagged table reported something other than a success");
        VesselBlockEntity vessel = ForgeTestSupport.blockEntity(helper, TABLE.above());
        check(helper, vessel != null && vessel.contents().count() == 1,
                "the dish did not reach the vessel above the tagged table");
        check(helper, serving.getMainHandItem().isEmpty(), "the forwarded dish stayed in the hand");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void taggedTableServesABareHand(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.SMOOTH_STONE);
        helper.setBlock(TABLE.above(), ModBlocks.PLATE.get());
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()));
        rightClick(helper, serving, TABLE);

        Player eater = mockPlayer(helper, ItemStack.EMPTY);
        PlayerInteractEvent.RightClickBlock event = rightClick(helper, eater, TABLE);
        check(helper, event.isCanceled(), "the tagged table did not forward an empty hand to the vessel above");
        check(helper, helper.getBlockState(TABLE.above()).is(ModBlocks.PLATE.get()), "the empty vessel was removed");
        check(helper, !hasItem(eater, ModItems.PLATE.get()), "the vessel was duplicated into the hand");
        helper.succeed();
    }

    /** 他MODや保護が「このブロックは使わせない」と決めた時は、器へ渡さない。 */
    @GameTest(template = "empty3x3x3")
    public static void aRefusedBlockDoesNotForwardToTheVesselAbove(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.SMOOTH_STONE);
        helper.setBlock(TABLE.above(), ModBlocks.SUSHI_GETA.get());
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()));

        PlayerInteractEvent.RightClickBlock event = rightClick(helper, serving, TABLE, Event.Result.DENY);
        check(helper, event.getUseBlock() == Event.Result.DENY, "the event lost the refusal before the forwarding");
        check(helper, !event.isCanceled(), "the forwarding took a right click that the block refused");
        VesselBlockEntity vessel = ForgeTestSupport.blockEntity(helper, TABLE.above());
        check(helper, vessel != null && vessel.contents().count() == 0,
                "a dish reached the vessel above a refused block");
        check(helper, serving.getMainHandItem().getCount() == 1, "the dish was used up on a refused block");

        Player bare = mockPlayer(helper, ItemStack.EMPTY);
        event = rightClick(helper, bare, TABLE, Event.Result.DENY);
        check(helper, !event.isCanceled(), "the forwarding took a bare hand on a refused block");
        check(helper, helper.getBlockState(TABLE.above()).is(ModBlocks.SUSHI_GETA.get()),
                "the vessel above a refused block was taken");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void untaggedBlockKeepsItsOwnInteraction(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.STONE);
        check(helper, !helper.getBlockState(TABLE).is(TableSurface.TABLE_SURFACES),
                "plain stone is in the table tag");
        helper.setBlock(TABLE.above(), ModBlocks.SUSHI_GETA.get());

        Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()));
        PlayerInteractEvent.RightClickBlock event = rightClick(helper, player, TABLE);
        check(helper, !event.isCanceled(), "a block outside the tag swallowed the right click");
        VesselBlockEntity vessel = ForgeTestSupport.blockEntity(helper, TABLE.above());
        check(helper, vessel != null && vessel.contents().count() == 0,
                "a dish was put into the vessel above a block outside the tag");
        check(helper, player.getMainHandItem().getCount() == 1, "the held dish was used up outside the tag");
        helper.succeed();
    }

    /** 自分の天板は、器があっても共通の振り分けを通さない（調理台の包丁やまな板の作業が先に来る）。 */
    @GameTest(template = "empty3x3x3")
    public static void ownTablesAreLeftToTheirOwnOrder(GameTestHelper helper) {
        Block[] ownTables = {
                ModBlocks.PREP_TABLE.get(), ModBlocks.SUSHI_COUNTER.get(), ModBlocks.ZATAKU.get(),
                ModBlocks.RAMEN_COUNTER.get(), ModBlocks.YATAI.get(), ModBlocks.ENDAI.get()
        };
        for (Block table : ownTables) {
            helper.setBlock(TABLE, table);
            check(helper, helper.getBlockState(TABLE).is(TableSurface.TABLE_SURFACES),
                    "an own table is missing from #rice_to_meet_you:table_surfaces: " + table);
            helper.setBlock(TABLE.above(), ModBlocks.SUSHI_GETA.get());
            Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()));
            PlayerInteractEvent.RightClickBlock event = rightClick(helper, player, TABLE);
            check(helper, !event.isCanceled(),
                    "the shared forwarding took the right click from an own table: " + table);
            VesselBlockEntity vessel = ForgeTestSupport.blockEntity(helper, TABLE.above());
            check(helper, vessel != null && vessel.contents().count() == 0,
                    "the shared forwarding put a dish into the vessel above an own table: " + table);
            helper.getLevel().destroyBlock(helper.absolutePos(TABLE.above()), false);
        }
        helper.succeed();
    }

    private static PlayerInteractEvent.RightClickBlock rightClick(GameTestHelper helper, Player player,
                                                                  BlockPos localPos) {
        return rightClick(helper, player, localPos, Event.Result.DEFAULT);
    }

    private static PlayerInteractEvent.RightClickBlock rightClick(GameTestHelper helper, Player player,
                                                                  BlockPos localPos, Event.Result useBlock) {
        BlockPos absolute = helper.absolutePos(localPos);
        BlockHitResult hit = new BlockHitResult(
                new Vec3(absolute.getX() + 0.5D, absolute.getY() + 1.0D, absolute.getZ() + 0.5D),
                Direction.UP, absolute, false);
        PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(player,
                InteractionHand.MAIN_HAND, absolute, hit);
        // 他のハンドラが決めた扱いは、post の前に置く（post の後では遅い）。
        event.setUseBlock(useBlock);
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
