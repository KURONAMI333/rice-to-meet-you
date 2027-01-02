package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.furniture.TatamiBlock;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

import net.minecraft.world.InteractionResult;
//? if >=26.1 {
/* *///?} else if >=1.21 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.TriState;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerInteractEvent;

/**
 * 他MODの机の上に置いた器を、その机への右クリックで操作できるようにする。
 *
 * <p>{@link TableSurface#TABLE_SURFACES} に入っているブロックは天板として扱い、真上に器がある時の
 * 右クリックを器へ渡す。器が受け付けた時だけブロックの操作を打ち切るので、器が無い時や
 * 受け付けない物を持っている時は、そのブロック本来の操作がそのまま動く。
 */
public final class TableSurfaceEvents {

    private TableSurfaceEvents() {
    }

    public static void forwardToTheVesselAbove(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() == TriState.FALSE) {
            // 保護プラグインや他MODが「このブロックを使わせない」と決めている時は何もしない。
            return;
        }
        Level level = event.getLevel();
        BlockState state = level.getBlockState(event.getPos());
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (TatamiBlock.tryToggleBorderlessWithShears(level, event.getPos(), state, player, stack)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        //? if >=26.1 {
        /*if (level.isClientSide()) {
        *///?} else {
        if (level.isClientSide) {
        //?}
            // 器の中身はサーバーだけが持つ。受け付けるかどうかはサーバーが決める。
            return;
        }
        if (!state.is(TableSurface.TABLE_SURFACES) || state.getBlock() instanceof TableSurfaceBlock) {
            return;
        }
        if (player.isSecondaryUseActive() && !stack.isEmpty()) {
            // しゃがみながら物を持っている時は、バニラと同じく設置を優先する。
            return;
        }
        if (stack.isEmpty()) {
            // メインハンドに物を持ったままのオフハンド素手イベントで誤食しないよう、メインハンド素手のみ通す。
            if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) {
                return;
            }
            InteractionResult result = TableSurface.useWithBareHand(level, event.getPos(), player, event.getHitVec());
            if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
            return;
        }
        //? if >=26.1 {
        /* InteractionResult result = TableSurface.useWithItem(
                level, event.getPos(), stack, player, event.getHand(), event.getHitVec());
        if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
        *///?} else if >=1.21 {
        ItemInteractionResult result = TableSurface.useWithItem(
                level, event.getPos(), stack, player, event.getHand(), event.getHitVec());
        if (result == ItemInteractionResult.SUCCESS || result == ItemInteractionResult.CONSUME) {
            event.setCanceled(true);
            event.setCancellationResult(result == ItemInteractionResult.CONSUME
                    ? InteractionResult.CONSUME : InteractionResult.SUCCESS);
        }
        //?} else {
        /*InteractionResult result = TableSurface.useWithItem(
                level, event.getPos(), stack, player, event.getHand(), event.getHitVec());
        if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
        *///?}
    }
}
