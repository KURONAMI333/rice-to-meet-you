package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OrderSheetProperties {

    private OrderSheetProperties() {
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item item : BuiltInRegistries.ITEM) {
                String id = BuiltInRegistries.ITEM.getKey(item).toString();
                if (!RamenStyles.IDS.contains(id)) {
                    continue;
                }
                for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
                    List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
                    for (int i = 0; i < items.size(); i++) {
                        int index = i;
                        //? if >=1.21.11 {
                        /* Identifier property = Identifier.fromNamespaceAndPath(
                        *///?} else {
                        ResourceLocation property = ResourceLocation.fromNamespaceAndPath(
                        //?}
                                RiceToMeetYou.MODID,
                                "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                        ItemProperties.register(item, property,
                                (stack, level, entity, seed) -> level(stack, form, index));
                    }
                }
            }
        });
    }

    private static float level(ItemStack stack, String form, int index) {
        RamenOrderData order = ModDataComponents.getRamenOrder(stack);
        if (order == null || !form.equals(order.form())) {
            return OrderSheet.defaultLevel(form, index);
        }
        int[] values = order.values();
        return index < values.length ? values[index] : OrderSheet.defaultLevel(form, index);
    }
}
