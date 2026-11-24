package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
*///?} else {
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?}
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

//? if >=1.21.11 {
/*@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?}
public final class OrderSheetProperties {

    //? if >=1.21.11 {
    /*private static final class OrderSheetLevelProperty implements RangeSelectItemModelProperty {
        private final String form;
        private final int index;
        private final MapCodec<OrderSheetLevelProperty> codec;

        OrderSheetLevelProperty(String form, int index) {
            this.form = form;
            this.index = index;
            this.codec = MapCodec.unit(this);
        }

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return level(stack, form, index);
        }

        @Override
        public MapCodec<OrderSheetLevelProperty> type() {
            return codec;
        }
    }

    @SubscribeEvent
    static void onRegisterRangeProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
            List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
            for (int i = 0; i < items.size(); i++) {
                Identifier property = Identifier.fromNamespaceAndPath(
                        RiceToMeetYou.MODID,
                        "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                event.register(property, new OrderSheetLevelProperty(form, i).type());
            }
        }
    }
    *///?} else {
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
                        ResourceLocation property = new ResourceLocation(
                                RiceToMeetYou.MODID,
                                "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                        ItemProperties.register(item, property,
                                (stack, level, entity, seed) -> level(stack, form, index));
                    }
                }
            }
        });
    }
    //?}

    private OrderSheetProperties() {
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
