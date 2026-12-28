// versioned source
//? if >=1.21.11 && <26.4 {
/*package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class OrderSheetPropertiesLegacy {

    private static final class OrderSheetLevelProperty implements RangeSelectItemModelProperty {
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
            return OrderSheetProperties.level(stack, form, index);
        }

        @Override
        public MapCodec<OrderSheetLevelProperty> type() {
            return codec;
        }
    }

    private OrderSheetPropertiesLegacy() {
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
}
*///?} else if <1.21.11 {
package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenStyles;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OrderSheetPropertiesLegacy {

    private OrderSheetPropertiesLegacy() {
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
                        ResourceLocation property = ResourceLocation.fromNamespaceAndPath(
                                RiceToMeetYou.MODID,
                                "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                        ItemProperties.register(item, property,
                                (stack, level, entity, seed) -> OrderSheetProperties.level(stack, form, index));
                    }
                }
            }
        });
    }
}
//?}
