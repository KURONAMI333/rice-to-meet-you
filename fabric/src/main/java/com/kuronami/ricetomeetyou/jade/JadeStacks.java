package com.kuronami.ricetomeetyou.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//? if >=26.1 {
/* import net.minecraft.nbt.NbtOps;
*///?} else {
import net.minecraft.nbt.Tag;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** サーバーから送るアイテムと、ツールチップに出す名前の組み立て。 */
final class JadeStacks {

    private JadeStacks() {
    }

    static void put(CompoundTag data, String key, ItemStack stack, HolderLookup.Provider registries) {
        if (!stack.isEmpty()) {
            //? if >=26.1 {
            /* data.put(key, (net.minecraft.nbt.Tag) ItemStack.CODEC
                    .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow());
            *///?} else {
            //? if >=1.21 {
            data.put(key, stack.save(registries));
            //?} else {
            /*data.put(key, stack.save(new CompoundTag()));
            *///?}
            //?}

        }
    }

    static ItemStack get(CompoundTag data, String key, HolderLookup.Provider registries) {
        //? if >=26.1 {
        /* if (!data.contains(key)) {
            return ItemStack.EMPTY;
        }
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE),
                data.getCompoundOrEmpty(key)).result().orElse(ItemStack.EMPTY);
        *///?} else {
        if (!data.contains(key, Tag.TAG_COMPOUND)) {
            return ItemStack.EMPTY;
        }
        //? if >=1.21 {
        return ItemStack.parseOptional(registries, data.getCompound(key));
        //?} else {
        /*return ItemStack.of(data.getCompound(key));
        *///?}
        //?}
    }

    /**
     * 名前をツールチップと同じ色で出す。不出来はアイテム名そのものが灰色で、上・特上はレアリティの色が付く。
     * 並のレアリティ（白）を重ねると不出来の灰色が消えるので、白以外の時だけ重ねる。
     */
    static Component name(ItemStack stack) {
        MutableComponent name = stack.getHoverName().copy();
        Rarity rarity = stack.getRarity();
        if (rarity != Rarity.COMMON) {
            //? if >=1.21 {
            name.withStyle(rarity.color());
            //?} else {
            /*name.withStyle(rarity.color);
            *///?}
        }
        return name;
    }

    static Component withCount(Component name, int count) {
        return Component.empty().append(name)
                .append(Component.literal(" ×" + count).withStyle(ChatFormatting.GRAY));
    }
}
