package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * プレイヤーへアイテムを渡す共通処理。
 * インベントリ内に合流可能な既存スタックがあればまずそこへ重ね、
 * 新規アイテムや余りだけ空のメインハンド→空きスロット→ドロップの順に渡す。
 */
public final class PlayerInventoryHelper {

    private PlayerInventoryHelper() {
    }

    public static void give(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (hasMergeableStack(player.getInventory(), stack)) {
            mergeIntoExisting(player.getInventory(), stack);
            if (stack.isEmpty()) {
                return;
            }
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            return;
        }
        if (!player.getInventory().add(stack) && !stack.isEmpty()) {
            //? if >=1.21.11 {
            /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(stack, false);
            //?}
        }
    }

    private static boolean hasMergeableStack(Inventory inventory, ItemStack stack) {
        int maxStack = stack.getMaxStackSize();
        if (maxStack <= 1) {
            return false;
        }
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack existing = inventory.getItem(i);
            if (!existing.isEmpty()
                    && existing.getCount() < Math.min(maxStack, existing.getMaxStackSize())
                    && ItemStacks.same(existing, stack)) {
                return true;
            }
        }
        return false;
    }

    private static void mergeIntoExisting(Inventory inventory, ItemStack stack) {
        int maxStack = stack.getMaxStackSize();
        for (int i = 0; i < inventory.getContainerSize() && !stack.isEmpty(); i++) {
            ItemStack existing = inventory.getItem(i);
            if (existing.isEmpty() || !ItemStacks.same(existing, stack)) {
                continue;
            }
            int limit = Math.min(maxStack, existing.getMaxStackSize());
            int space = limit - existing.getCount();
            if (space <= 0) {
                continue;
            }
            int move = Math.min(space, stack.getCount());
            existing.grow(move);
            stack.shrink(move);
            inventory.setChanged();
        }
    }
}
