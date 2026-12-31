package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * 他MODの机の上に置いた器を、その机への右クリックで操作できるようにする。
 *
 * <p>{@link TableSurface#TABLE_SURFACES} に入っているブロックは天板として扱い、真上に器がある時の
 * 右クリックを器へ渡す。器が受け付けた時だけブロックの操作を打ち切るので、器が無い時や
 * 受け付けない物を持っている時は、そのブロック本来の操作がそのまま動く。
 */
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID)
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
        if (event.getUseBlock() == net.minecraftforge.eventbus.api.Event.Result.DENY) {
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
        InteractionResult result = TableSurface.useWithItem(
                level, event.getPos(), stack, player, event.getHand(), event.getHitVec());
        if (result == InteractionResult.SUCCESS || result == InteractionResult.CONSUME) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }
}
