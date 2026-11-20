package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class VesselStateGameTests {

    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void destroyingAVesselClearsItsBlockEntity(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(VESSEL);
        VesselBlockEntity before = helper.getBlockEntity(VESSEL);
        before.contents().place(0.2F, 0.2F, new ItemStack(ModItems.SUSHI_RICE.get()));
        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity after = helper.getBlockEntity(VESSEL);
        verify(helper, after.contents().isEmpty(),
                "a rebuilt donburi kept the ingredients of the destroyed one: "
                        + after.contents().cellsForPersistence());
        helper.succeed();
    }

    /**
     * ブロックの入れ替え時にブロックエンティティの削除が走らなかった場合（チャンクが level に無い扱いの
     * 間隔で setBlock が起きた場合）、消えた器のブロックエンティティが次の器に使い回される。
     * 使い回されると器の種類（capacity・grid）が前の器のままになり、丼に2つ目を置けなくなる。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aVesselBlockEntityLeftWithoutItsBlockIsNotReused(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(VESSEL);
        helper.setBlock(VESSEL, ModBlocks.ISSHOBIN.get().defaultBlockState());
        VesselBlockEntity isshobin = helper.getBlockEntity(VESSEL);
        isshobin.contents().place(0.2F, 0.2F, new ItemStack(ModItems.SUSHI_RICE.get()));

        LevelChunk chunk = (LevelChunk) helper.getLevel().getChunkAt(abs);
        chunk.setLoaded(false);
        try {
            helper.getLevel().removeBlock(abs, false);
        } finally {
            chunk.setLoaded(true);
        }
        verify(helper, helper.getLevel().getBlockEntity(abs) != null,
                "the block entity of the removed vessel did not stay behind, so the setup is broken");

        helper.setBlock(VESSEL, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity donburi = helper.getBlockEntity(VESSEL);
        verify(helper, donburi.definition().id().equals("donburi"),
                "the block entity of another vessel was reused for a donburi: definition="
                        + donburi.definition().id() + " contents=" + donburi.contents().cellsForPersistence());

        ItemInteractionResult rice = placeOnVessel(helper, new ItemStack(ModItems.SUSHI_RICE.get()), 0.2F, 0.2F);
        verify(helper, rice == ItemInteractionResult.SUCCESS, "the first ingredient was not placed: " + rice);
        ItemInteractionResult piece = placeOnVessel(helper, new ItemStack(ModItems.SASHIMI_PIECE.get()),
                0.5F, 0.5F);
        verify(helper, piece == ItemInteractionResult.SUCCESS,
                "the second ingredient was not placed on the donburi: " + piece
                        + " definition=" + donburi.definition().id()
                        + " contents=" + donburi.contents().cellsForPersistence());
        helper.succeed();
    }

    private static ItemInteractionResult placeOnVessel(GameTestHelper helper, ItemStack stack, float u, float v) {
        BlockState state = helper.getBlockState(VESSEL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hit(helper.absolutePos(VESSEL), u, v));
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
