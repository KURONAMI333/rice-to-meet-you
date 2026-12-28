package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.item.ItemStack;

public final class OrderSheetProperties {

    private OrderSheetProperties() {
    }

    static float level(ItemStack stack, String form, int index) {
        RamenOrderData order = ModDataComponents.getRamenOrder(stack);
        if (order == null || !form.equals(order.form())) {
            return OrderSheet.defaultLevel(form, index);
        }
        int[] values = order.values();
        return index < values.length ? values[index] : OrderSheet.defaultLevel(form, index);
    }
}
