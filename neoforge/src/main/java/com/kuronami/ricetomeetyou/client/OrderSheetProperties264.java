// versioned source
//? if >=26.4 {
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

public final class OrderSheetProperties264 {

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

    private OrderSheetProperties264() {
    }

    public static void register() {
        for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
            List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
            for (int i = 0; i < items.size(); i++) {
                Identifier property = Identifier.fromNamespaceAndPath(
                        RiceToMeetYou.MODID,
                        "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                NeoForgeClientRegistrar.rangeProperty(property, new OrderSheetLevelProperty(form, i).type());
            }
        }
    }
}
*///?}
