package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//? if >=26.1 {
/* import net.minecraft.util.TriState;
*///?} else {
import net.neoforged.neoforge.common.util.TriState;
//?}
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 他MODの机の上に置いた器を、その机への右クリックで操作できるようにする。
 *
 * <p>{@link TableSurface#TABLE_SURFACES} に入っているブロックは天板として扱い、真上に器がある時の
 * 右クリックを器へ渡す。器が受け付けた時だけブロックの操作を打ち切るので、器が無い時や
 * 受け付けない物を持っている時は、そのブロック本来の操作がそのまま動く。
 */
@EventBusSubscriber(modid = RiceToMeetYou.MODID)
public final class TableSurfaceEvents {

    private TableSurfaceEvents() {
    }

    @SubscribeEvent
    static void forwardToTheVesselAbove(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        //? if >=26.1 {
        /* if (level.isClientSide()) {
        *///?} else {
        if (level.isClientSide) {
        //?}
            // 器の中身はサーバーだけが持つ。受け付けるかどうかはサーバーが決める。
            return;
        }
        if (event.getUseBlock() == TriState.FALSE) {
            // 保護プラグインや他MODが「このブロックを使わせない」と決めている時は、器へ渡さない。
            return;
        }
        BlockState state = level.getBlockState(event.getPos());
        if (!state.is(TableSurface.TABLE_SURFACES) || state.getBlock() instanceof TableSurfaceBlock) {
            return;
        }
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (player.isSecondaryUseActive() && !stack.isEmpty()) {
            // しゃがみながら物を持っている時は、バニラと同じく設置を優先する。
            return;
        }
        //? if >=26.1 {
        /* InteractionResult result = stack.isEmpty()
                ? TableSurface.useWithBareHand(level, event.getPos(), player)
                : TableSurface.useWithItem(level, event.getPos(), stack, player, event.getHitVec());
        if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
        *///?} else {
        if (stack.isEmpty()) {
            InteractionResult result = TableSurface.useWithBareHand(level, event.getPos(), player);
            if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
        } else {
            net.minecraft.world.ItemInteractionResult result = TableSurface.useWithItem(
                    level, event.getPos(), stack, player, event.getHitVec());
            if (result == net.minecraft.world.ItemInteractionResult.SUCCESS
                    || result == net.minecraft.world.ItemInteractionResult.CONSUME) {
                event.setCanceled(true);
                event.setCancellationResult(result == net.minecraft.world.ItemInteractionResult.CONSUME
                        ? InteractionResult.CONSUME : InteractionResult.SUCCESS);
            }
        }
        //?}
    }
}
