package com.kuronami.ricetomeetyou.guide;

import net.minecraft.network.chat.Component;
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
 * {@code rice_to_meet_you:washoku} guide when Kuronami's Guide is installed. Without the guide mod,
 * a short action-bar note explains what is missing instead of failing silently.
 */
public final class WashokuGuideItem extends Item {

    /** The guide book id opened by this item. */
    public static final String BOOK_ID = "rice_to_meet_you:washoku";
    /** Shown on the action bar when the guide mod is not installed. */
    public static final String MISSING_GUIDE_KEY = "message.rice_to_meet_you.guide_requires_kg";

    public WashokuGuideItem(Properties properties) {
        super(properties);
    }

    //? if >=1.21.11 {
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() && !WashokuGuideOpener.open(BOOK_ID)) {
            player.sendOverlayMessage(Component.translatable(MISSING_GUIDE_KEY));
        }
        return InteractionResult.SUCCESS;
    }
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide() && !WashokuGuideOpener.open(BOOK_ID)) {
            player.displayClientMessage(Component.translatable(MISSING_GUIDE_KEY), true);
        }
        return InteractionResultHolder.success(stack);
    }
    //?}
}
