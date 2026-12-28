package com.kuronami.ricetomeetyou.guide;

import net.minecraft.world.InteractionHand;
//? if >=1.21.11 {
/*import net.minecraft.world.InteractionResult;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Washoku Cookbook: a single-book guide for this mod. Right-clicking on the client opens the
 * {@code rice_to_meet_you:washoku} guide in Kuronami's Guide. Failures are logged with a stack
 * trace instead of shown in chat.
 */
public final class WashokuGuideItem extends Item {

    /** The guide book id opened by this item. */
    public static final String BOOK_ID = "rice_to_meet_you:washoku";

    public WashokuGuideItem(Properties properties) {
        super(properties);
    }

    //? if >=1.21.11 {
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            WashokuGuideOpener.open(BOOK_ID);
        }
        return InteractionResult.SUCCESS;
    }
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            WashokuGuideOpener.open(BOOK_ID);
        }
        return InteractionResultHolder.success(stack);
    }
    //?}
}
