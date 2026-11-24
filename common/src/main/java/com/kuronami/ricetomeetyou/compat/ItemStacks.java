package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if <1.21 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
*///?}

/** 1.20.1 と 1.21+ で名前が変わった ItemStack の口を1か所にまとめる。 */
public final class ItemStacks {

    private ItemStacks() {
    }

    public static boolean same(ItemStack a, ItemStack b) {
        //? if >=1.21 {
        return ItemStack.isSameItemSameComponents(a, b);
        //?} else {
        /*return ItemStack.isSameItemSameTags(a, b);
        *///?}
    }

    public static void setCustomName(ItemStack stack, net.minecraft.network.chat.Component name) {
        //? if >=1.21 {
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, name);
        //?} else {
        /*stack.setHoverName(name);
        *///?}
    }

    public static net.minecraft.network.chat.Component customName(ItemStack stack) {
        //? if >=1.21 {
        return stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        //?} else {
        /*return stack.hasCustomHoverName() ? stack.getHoverName() : null;
        *///?}
    }

    public static void consume(ItemStack stack, int count, Player player) {
        //? if >=1.21 {
        stack.consume(count, player);
        //?} else {
        /*stack.shrink(count);
        *///?}
    }

    //? if <1.21 {
    /*public static CompoundTag save1201(ItemStack stack) {
        return stack.save(new CompoundTag());
    }

    public static ItemStack parse1201(Tag tag) {
        return tag instanceof CompoundTag compound ? ItemStack.of(compound) : ItemStack.EMPTY;
    }

    public static java.util.Optional<ItemStack> parseOptional1201(Tag tag) {
        return java.util.Optional.of(parse1201(tag));
    }
    *///?}
}
