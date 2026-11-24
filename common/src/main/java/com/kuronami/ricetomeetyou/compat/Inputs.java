//? if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class Inputs {
    private Inputs() {
    }

    public static net.minecraft.world.item.crafting.CraftingInput of(int width, int height, List<ItemStack> stacks) {
        return net.minecraft.world.item.crafting.CraftingInput.of(width, height, stacks);
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import java.util.List;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public final class Inputs {
    private Inputs() {
    }

    public static SimpleContainer of(int width, int height, List<ItemStack> stacks) {
        SimpleContainer container = new SimpleContainer(width * height);
        for (int i = 0; i < stacks.size() && i < container.getContainerSize(); i++) {
            container.setItem(i, stacks.get(i));
        }
        return container;
    }
}
*///?}
