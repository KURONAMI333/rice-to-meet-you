//? if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

public final class Containers1201 {
    private Containers1201() {
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

public final class Containers1201 {

    private Containers1201() {
    }

    public static NonNullList<ItemStack> itemsOf(Container container) {
        NonNullList<ItemStack> items = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) {
            items.set(i, container.getItem(i));
        }
        return items;
    }

    public static void saveAll(CompoundTag tag, Container container) {
        ContainerHelper.saveAllItems(tag, itemsOf(container));
    }

    public static void loadAll(CompoundTag tag, Container container) {
        NonNullList<ItemStack> items = itemsOf(container);
        ContainerHelper.loadAllItems(tag, items);
        for (int i = 0; i < items.size(); i++) {
            container.setItem(i, items.get(i));
        }
    }
}
*///?}
